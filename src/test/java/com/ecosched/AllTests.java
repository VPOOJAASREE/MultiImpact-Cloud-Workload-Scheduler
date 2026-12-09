package com.ecosched;

import com.ecosched.core.*;
import com.ecosched.model.*;
import com.ecosched.sim.*;
import java.nio.file.Path;
import java.util.*;

/**
 * Dependency-free test runner. In VS Code: open this file and click "Run" above main().
 * Exits with status 1 if any check fails.
 */
public final class AllTests {
    static int passed = 0, failed = 0;

    static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }
    static boolean near(double a, double b, double tol) { return Math.abs(a - b) <= tol; }

    static Job job(World w, String home, int vcpu, int dur, double input, int arrival, int deadline, Set<String> allowed, int sec, double maxCost) {
        return new Job(1, "t", vcpu, vcpu * 4, dur, input, input * 0.1, arrival, deadline, home, allowed, sec, 3, maxCost, 300);
    }

    public static void main(String[] args) throws Exception {
        World w = new World(Path.of("data"));
        Set<String> all = new LinkedHashSet<>(w.regionIds);
        CandidateGenerator gen = new CandidateGenerator(w.ctx);
        CapacityTimeline empty = new CapacityTimeline(w.ctx);

        // --- Phase 3 master-data integration ---
        check("Phase 2 master CSV is loaded instead of synthetic fallback",
            w.env.dataClass("ap-southeast-1").startsWith("PHASE2_MASTER_STATIC"));
        check("only globally complete pollutants are activated",
            w.activePollutants().equals(Set.of("CO2")));
        check("Singapore EMA 2024 CO2 factor is loaded in g/kWh",
            near(w.env.factor("ap-southeast-1", 0).co2(), 400.907, 1e-9));
        check("missing SO2 is not activated as a scoring dimension",
            !w.activePollutants().contains("SO2"));
        check("Phase 3 MultiImpact weights only available factors",
            near(((Strategy.MultiImpact) w.multiImpactStrategy()).weights().so2(), 0, 1e-12)
            && near(((Strategy.MultiImpact) w.multiImpactStrategy()).weights().co2(), 0.6, 1e-12));

        // --- energy and emission arithmetic ---
        Region r = w.ctx.region("us-east-1");
        Job j = job(w, "us-east-1", 10, 2, 0, 0, 30, all, 1, 1000);
        double expectedHourly = (10 * (1.0 + 0.6 * 3.0) + 40 * 0.4) / 1000.0 * r.pue();
        check("hourly energy matches formula", near(w.ctx.energy().hourlyKwh(j, r), expectedHourly, 1e-9));
        Emissions e = gen.model().exec(j, r, 5, w.env);
        double exp = expectedHourly * (w.env.factor("us-east-1", 5).co2() + w.env.factor("us-east-1", 6).co2());
        check("exec CO2 sums factor over each execution hour", near(e.co2(), exp, 1e-9));

        // --- candidate generation ---
        List<Candidate> cands = gen.generate(j, empty, w.env);
        check("RUN candidate exists at arrival in home region",
            cands.stream().anyMatch(c -> c.feasible() && c.action == Action.RUN && c.region.equals("us-east-1") && c.start == 0));
        check("no candidate completes after the deadline",
            cands.stream().filter(Candidate::feasible).allMatch(c -> c.completion <= j.deadline()));
        check("WAIT candidates only in home region",
            cands.stream().filter(c -> c.action == Action.WAIT).allMatch(c -> c.region.equals("us-east-1")));
        check("TRANSFER candidates only in other regions",
            cands.stream().filter(c -> c.action == Action.TRANSFER).noneMatch(c -> c.region.equals("us-east-1")));

        // --- feasibility rules ---
        Job restricted = job(w, "us-east-1", 4, 2, 5, 0, 30, new LinkedHashSet<>(List.of("us-east-1")), 1, 1000);
        check("disallowed regions are rejected",
            gen.generate(restricted, empty, w.env).stream().filter(c -> !c.region.equals("us-east-1")).allMatch(c -> "REGION_NOT_ALLOWED".equals(c.rejectReason)));
        Job secret = job(w, "eu-central-1", 4, 2, 5, 0, 30, all, 3, 1000);
        check("security clearance rejects lower-clearance regions",
            gen.generate(secret, empty, w.env).stream().filter(c -> c.region.equals("ap-south-1")).allMatch(c -> "SECURITY_CLEARANCE".equals(c.rejectReason)));
        Job tight = job(w, "us-east-1", 4, 5, 10000, 0, 6, all, 1, 1000);
        check("huge data cannot be transferred before a tight deadline",
            gen.generate(tight, empty, w.env).stream().filter(c -> c.action == Action.TRANSFER).noneMatch(Candidate::feasible));
        Job cheap = job(w, "us-east-1", 32, 6, 5, 0, 30, all, 1, 0.01);
        check("cost limit rejects everything", gen.generate(cheap, empty, w.env).stream().noneMatch(Candidate::feasible));
        RunResult none = new Simulator(w.ctx).run(List.of(cheap), new Strategy.MultiImpact(), w.env, w.env, true);
        check("job with no feasible option is reported NO_FEASIBLE_SCHEDULE",
            none.metrics().infeasible == 1 && none.decisions().get(0).status().equals("NO_FEASIBLE_SCHEDULE"));

        // --- capacity ---
        CapacityTimeline tl = new CapacityTimeline(w.ctx);
        tl.commit(r, 0, 3, 120, 100);
        check("full region rejects overlapping job", !tl.fits(r, 1, 2, 1, 1));
        check("full region accepts job after the busy window", tl.fits(r, 3, 2, 1, 1));

        // --- strategies ---
        Job flex = job(w, "ap-south-1", 8, 3, 10, 10, 60, all, 1, 1000);
        List<Candidate> feas = gen.generate(flex, empty, w.env).stream().filter(Candidate::feasible).toList();
        Candidate conv = new Strategy.Conventional().choose(flex, new ArrayList<>(feas));
        Candidate carb = new Strategy.CarbonOnly().choose(flex, new ArrayList<>(feas));
        check("Conventional picks the earliest start", conv.start == feas.stream().mapToInt(c -> c.start).min().getAsInt());
        check("CarbonOnly picks the minimum CO2", near(carb.total().co2(), feas.stream().mapToDouble(c -> c.total().co2()).min().getAsDouble(), 1e-9));
        Candidate multi = new Strategy.MultiImpact().choose(flex, new ArrayList<>(feas));
        check("MultiImpact choice is feasible and has the lowest score",
            multi.feasible() && feas.stream().allMatch(c -> multi.score <= c.score + 1e-12));
        check("weights sum to 1", near(Weights.defaults().sum(), 1.0, 1e-9)
            && near(Weights.withPollutants(true, true, false, false).sum(), 1.0, 1e-9) && near(Weights.withEnvShare(0.4).sum(), 1.0, 1e-9));

        // --- simulator ---
        List<Job> workload = WorkloadGenerator.generate(WorkloadGenerator.Params.defaults(60), 7, w.ctx.regions());
        List<Job> again = WorkloadGenerator.generate(WorkloadGenerator.Params.defaults(60), 7, w.ctx.regions());
        check("workload generation is deterministic for a seed", workload.equals(again));
        check("all generated jobs pass validation", workload.stream().allMatch(x -> x.validate(new HashSet<>(w.regionIds)).isEmpty()));
        Simulator sim = new Simulator(w.ctx);
        RunMetrics a = sim.run(workload, new Strategy.MultiImpact(), w.env, w.env, false).metrics();
        RunMetrics b = sim.run(workload, new Strategy.MultiImpact(), w.env, w.env, false).metrics();
        check("simulation is reproducible", a.co2 == b.co2 && a.cost == b.cost && a.scheduled == b.scheduled);
        for (Strategy s : List.of(new Strategy.Conventional(), new Strategy.CarbonOnly(), new Strategy.MultiImpact())) {
            RunMetrics m = sim.run(workload, s, w.env, w.env, false).metrics();
            check(s.name() + ": scheduled + infeasible = jobs", m.scheduled + m.infeasible == workload.size());
            check(s.name() + ": every scheduled job meets its deadline", near(m.deadlineMetRatio, m.scheduled / workload.size(), 1e-12));
            check(s.name() + ": utilization within 0..1", m.utilization >= 0 && m.utilization <= 1);
        }

        // --- statistics (reference values computed with scipy) ---
        double[] x = {10, 12, 11, 13, 15, 9, 14, 12}, y = {9, 11, 12, 10, 12, 8, 12, 10};
        Stats.Paired p = Stats.paired(x, y);
        check("paired t statistic matches scipy", near(p.t(), 3.24037034920393, 1e-9));
        check("paired p-value matches scipy", near(p.p(), 0.014245753043853024, 1e-9));
        Stats.Paired extreme = Stats.paired(new double[]{1000000, 1000001, 1000002, 1000003, 1000004}, new double[]{0, 0, 0, 0, 0});
        check("extreme paired t-test retains a nonzero tail probability", extreme.p() > 0 && extreme.p() < 1e-15);
        check("t critical (df=7) matches scipy", near(Stats.tCritical(7), 2.364624251592784, 1e-6));
        check("t critical (df=29) matches scipy", near(Stats.tCritical(29), 2.045229642132703, 1e-6));

        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        if (failed > 0) System.exit(1);
    }
}
