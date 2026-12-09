package com.ecosched.web;

import com.ecosched.World;
import com.ecosched.core.*;
import com.ecosched.model.*;
import com.ecosched.sim.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Local dashboard + JSON API using only the JDK's built-in HTTP server. */
public final class DashboardServer {
    private final World world;
    private final CandidateGenerator gen;
    private HttpServer server;

    public DashboardServer(World world) { this.world = world; this.gen = new CandidateGenerator(world.ctx); }

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", this::index);
        server.createContext("/api/regions", ex -> safe(ex, this::regions));
        server.createContext("/api/schedule", ex -> safe(ex, this::schedule));
        server.createContext("/api/compare", ex -> safe(ex, this::compare));
        server.start();
        System.out.println("Dashboard running at http://localhost:" + port);
    }

    public void stop() { if (server != null) server.stop(0); }

    private interface Handler { Object handle(HttpExchange ex) throws Exception; }

    private void safe(HttpExchange ex, Handler h) throws IOException {
        int code = 200; Object body;
        try { body = h.handle(ex); }
        catch (IllegalArgumentException e) { code = 400; body = Json.obj("error", e.getMessage()); }
        catch (Exception e) { code = 500; body = Json.obj("error", "internal error: " + e); }
        send(ex, code, "application/json; charset=utf-8", Json.write(body).getBytes(StandardCharsets.UTF_8));
    }

    private void send(HttpExchange ex, int code, String type, byte[] data) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, data.length);
        ex.getResponseBody().write(data);
        ex.close();
    }

    private void index(HttpExchange ex) throws IOException {
        if (!ex.getRequestURI().getPath().equals("/")) { send(ex, 404, "text/plain", "Not found".getBytes()); return; }
        try (InputStream in = DashboardServer.class.getResourceAsStream("/web/index.html")) {
            if (in == null) { send(ex, 500, "text/plain", "index.html missing".getBytes()); return; }
            send(ex, 200, "text/html; charset=utf-8", in.readAllBytes());
        }
    }

    private Object regions(HttpExchange ex) {
        List<Object> out = new ArrayList<>();
        for (Region r : world.ctx.regions()) {
            List<Object> day = new ArrayList<>();
            for (int s = 0; s < 24; s++) {
                Emissions f = world.env.factor(r.id(), s);
                var active = world.activePollutants();
                day.add(Json.obj("co2", active.contains("CO2") ? f.co2() : null,
                    "so2", active.contains("SO2") ? f.so2() : null,
                    "nox", active.contains("NOX") ? f.nox() : null,
                    "pm25", active.contains("PM2.5") ? f.pm25() : null));
            }
            out.add(Json.obj("id", r.id(), "name", r.name(), "zone", r.zone(), "clearance", r.clearance(),
                "vcpu", r.vcpuCapacity(), "price", r.pricePerVcpuHour(), "egress", r.egressPerGb(), "pue", r.pue(),
                "regionDataClass", r.dataClass(), "envDataClass", world.env.dataClass(r.id()),
                "activePollutants", world.activePollutants(), "day", day));
        }
        return out;
    }

    private Map<String, String> params(HttpExchange ex) throws IOException {
        String raw = ex.getRequestMethod().equals("POST")
            ? new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8) : Optional.ofNullable(ex.getRequestURI().getRawQuery()).orElse("");
        Map<String, String> m = new HashMap<>();
        for (String kv : raw.split("&")) {
            if (kv.isEmpty()) continue;
            int i = kv.indexOf('=');
            String k = URLDecoder.decode(i < 0 ? kv : kv.substring(0, i), StandardCharsets.UTF_8);
            String v = i < 0 ? "" : URLDecoder.decode(kv.substring(i + 1), StandardCharsets.UTF_8);
            m.put(k, v);
        }
        return m;
    }

    private static double num(Map<String, String> p, String k, double def) {
        String v = p.get(k);
        if (v == null || v.isBlank()) return def;
        try { return Double.parseDouble(v.trim()); } catch (NumberFormatException e) { throw new IllegalArgumentException(k + " must be a number"); }
    }

    private Object schedule(HttpExchange ex) throws IOException {
        Map<String, String> p = params(ex);
        Set<String> known = new HashSet<>(world.regionIds);
        int arrivalHour = (int) num(p, "arrivalHour", 0);
        int duration = (int) num(p, "durationH", 2);
        int windowH = (int) num(p, "deadlineWindowH", 24);
        String allowedRaw = p.getOrDefault("allowed", "all");
        Set<String> allowed = allowedRaw.equals("all") || allowedRaw.isBlank() ? new LinkedHashSet<>(world.regionIds)
            : new LinkedHashSet<>(Arrays.stream(allowedRaw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
        Job job = new Job(1, p.getOrDefault("name", "my-job"), (int) num(p, "vcpu", 8), num(p, "memGb", 32), duration,
            num(p, "inputGb", 20), num(p, "outputGb", 2), arrivalHour, arrivalHour + duration + windowH,
            p.getOrDefault("home", world.regionIds.get(0)), allowed, (int) num(p, "securityLevel", 1),
            (int) num(p, "priority", 3), num(p, "maxCost", 50), num(p, "maxLatencyMs", 250));
        List<String> errors = job.validate(known);
        if (!errors.isEmpty()) throw new IllegalArgumentException(String.join("; ", errors));

        CapacityTimeline tl = new CapacityTimeline(world.ctx);
        List<Candidate> all = gen.generate(job, tl, world.env);
        List<Candidate> feasible = all.stream().filter(Candidate::feasible).toList();

        Map<String, Object> decisions = new LinkedHashMap<>();
        Candidate multiChoice = null;
        for (var s : new ExperimentRunner(world, 1, 2).baselineStrategies().entrySet()) {
            Candidate c = s.getValue().choose(job, new ArrayList<>(feasible));
            if (s.getKey().equals("MultiImpact")) multiChoice = c;
            decisions.put(s.getKey(), c == null ? Json.obj("status", "NO_FEASIBLE_SCHEDULE", "explanation", Explainer.explain(job, null, all, world.activePollutants()))
                : decision(c, Explainer.explain(job, c, all, world.activePollutants())));
        }
        List<Object> table = new ArrayList<>();
        List<Candidate> sorted = new ArrayList<>(feasible);
        sorted.sort(Comparator.comparingDouble(c -> c.score));
        for (Candidate c : sorted.stream().limit(20).toList()) table.add(candidate(c));
        Map<String, Integer> rejected = new TreeMap<>();
        for (Candidate c : all) if (!c.feasible()) rejected.merge(c.rejectReason + " @ " + c.region, 1, Integer::sum);
        return Json.obj("decisions", decisions, "topCandidates", table, "rejected", rejected,
            "feasibleCount", feasible.size(), "totalCandidates", all.size());
    }

    private Map<String, Object> decision(Candidate c, String explanation) {
        Emissions e = c.total();
        return Json.obj("status", "SCHEDULED", "action", c.action, "region", c.region, "start", c.start, "completion", c.completion,
            "co2", world.activePollutants().contains("CO2") ? e.co2() : null,
            "so2", world.activePollutants().contains("SO2") ? e.so2() : null,
            "nox", world.activePollutants().contains("NOX") ? e.nox() : null,
            "pm25", world.activePollutants().contains("PM2.5") ? e.pm25() : null,
            "cost", c.cost, "transferGb", c.transferGb,
            "explanation", explanation);
    }

    private Map<String, Object> candidate(Candidate c) {
        Emissions e = c.total();
        return Json.obj("action", c.action, "region", c.region, "start", c.start, "completion", c.completion,
            "co2", world.activePollutants().contains("CO2") ? e.co2() : null,
            "so2", world.activePollutants().contains("SO2") ? e.so2() : null,
            "nox", world.activePollutants().contains("NOX") ? e.nox() : null,
            "pm25", world.activePollutants().contains("PM2.5") ? e.pm25() : null,
            "cost", c.cost, "score", c.score);
    }

    private Object compare(HttpExchange ex) throws IOException {
        Map<String, String> p = params(ex);
        int jobs = (int) num(p, "jobs", 100), seeds = (int) num(p, "seeds", 10);
        if (jobs < 1 || jobs > 1000 || seeds < 2 || seeds > 50) throw new IllegalArgumentException("jobs must be 1..1000 and seeds 2..50");
        ExperimentRunner runner = new ExperimentRunner(world, jobs, seeds);
        Map<String, List<RunMetrics>> res = runner.evaluate(WorkloadGenerator.Params.defaults(jobs), 1, 0, new ExperimentRunner(world, 1, 2).baselineStrategies());
        Map<String, Object> means = new LinkedHashMap<>();
        for (var e : res.entrySet()) {
            Map<String, Object> m = new LinkedHashMap<>();
            for (int k = 0; k < RunMetrics.NAMES.length; k++) {
                String metric = RunMetrics.NAMES[k];
                boolean available = switch (metric) {
                    case "co2_g" -> world.activePollutants().contains("CO2");
                    case "so2_g" -> world.activePollutants().contains("SO2");
                    case "nox_g" -> world.activePollutants().contains("NOX");
                    case "pm25_g" -> world.activePollutants().contains("PM2.5");
                    default -> true;
                };
                m.put(metric, available ? Stats.mean(ExperimentRunner.column(e.getValue(), k)) : null);
            }
            means.put(e.getKey(), m);
        }
        Map<String, Object> tests = new LinkedHashMap<>();
        for (String metric : new String[]{"co2_g", "cost_usd", "mean_completion_h"}) {
            int k = RunMetrics.indexOf(metric);
            Stats.Paired t = Stats.paired(ExperimentRunner.column(res.get("MultiImpact"), k), ExperimentRunner.column(res.get("CarbonOnly"), k));
            double base = Stats.mean(ExperimentRunner.column(res.get("CarbonOnly"), k));
            tests.put(metric, Json.obj("pctDiff", base == 0 ? 0 : t.meanDiff() / base * 100, "p", t.p()));
        }
        return Json.obj("jobs", jobs, "seeds", seeds, "dataClass", world.env.dataClass(world.regionIds.get(0)),
            "activePollutants", world.activePollutants(), "means", means, "multiVsCarbonOnly", tests);
    }
}
