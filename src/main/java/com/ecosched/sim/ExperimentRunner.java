package com.ecosched.sim;

import com.ecosched.World;
import com.ecosched.core.*;
import com.ecosched.env.*;
import com.ecosched.model.Job;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Reproducible experiments: baseline, scenarios, uncertainty, pollutant ablation, weight sensitivity. */
public final class ExperimentRunner {
    private final World world;
    private final int jobs, seeds;
    private PrintWriter runs, summary, paired;

    public ExperimentRunner(World world, int jobs, int seeds) { this.world = world; this.jobs = jobs; this.seeds = seeds; }

    public Map<String, Strategy> baselineStrategies() {
        Map<String, Strategy> m = new LinkedHashMap<>();
        m.put("Conventional", new Strategy.Conventional());
        m.put("CarbonOnly", new Strategy.CarbonOnly());
        m.put("MultiImpact", world.multiImpactStrategy());
        return m;
    }

    /** Runs every strategy on seeds 1..n and returns per-seed metrics aligned by seed. */
    public Map<String, List<RunMetrics>> evaluate(WorkloadGenerator.Params wp, double bandwidthScale, double noiseSigma,
                                                  Map<String, Strategy> strategies) {
        return evaluate(wp, bandwidthScale, noiseSigma, -1, strategies);
    }

    /** kwhPerGb &lt; 0 keeps the world's default transfer energy. */
    public Map<String, List<RunMetrics>> evaluate(WorkloadGenerator.Params wp, double bandwidthScale, double noiseSigma,
                                                  double kwhPerGb, Map<String, Strategy> strategies) {
        SimContext ctx = bandwidthScale == 1.0 ? world.ctx : world.ctx.withNetwork(world.ctx.network().scaleBandwidth(bandwidthScale));
        if (kwhPerGb >= 0) ctx = ctx.withEnergy(ctx.energy().withTransfer(kwhPerGb));
        Simulator sim = new Simulator(ctx);
        Map<String, List<RunMetrics>> out = new LinkedHashMap<>();
        strategies.keySet().forEach(k -> out.put(k, new ArrayList<>()));
        for (int seed = 1; seed <= seeds; seed++) {
            List<Job> workload = WorkloadGenerator.generate(wp, seed, ctx.regions());
            EnvData decisionEnv = noiseSigma > 0 ? new NoisyEnvData(world.env, world.regionIds, noiseSigma, seed) : world.env;
            for (var e : strategies.entrySet())
                out.get(e.getKey()).add(sim.run(workload, e.getValue(), decisionEnv, world.env, false).metrics());
        }
        return out;
    }

    public void runAll(Path outDir) throws IOException {
        Files.createDirectories(outDir);
        runs = new PrintWriter(Files.newBufferedWriter(outDir.resolve("runs.csv")));
        summary = new PrintWriter(Files.newBufferedWriter(outDir.resolve("summary.csv")));
        paired = new PrintWriter(Files.newBufferedWriter(outDir.resolve("paired_tests.csv")));
        runs.println("scenario,seed,strategy," + String.join(",", RunMetrics.NAMES));
        summary.println("scenario,strategy,metric,mean,sd,ci95_half_width,n");
        paired.println("scenario,strategy_a,strategy_b,metric,mean_a,mean_b,mean_diff,pct_diff,t,df,p_value,ci95_low,ci95_high,n");

        WorkloadGenerator.Params base = WorkloadGenerator.Params.defaults(jobs);
        log("baseline");
        record("baseline", evaluate(base, 1, 0, baselineStrategies()));

        log("deadline tightness");
        record("deadline_tight", evaluate(new WorkloadGenerator.Params(jobs, 48, 0.3, 1), 1, 0, baselineStrategies()));
        record("deadline_relaxed", evaluate(new WorkloadGenerator.Params(jobs, 48, 2.0, 1), 1, 0, baselineStrategies()));

        log("bandwidth");
        record("bandwidth_low_0.1x", evaluate(base, 0.1, 0, baselineStrategies()));
        record("bandwidth_high_4x", evaluate(base, 4.0, 0, baselineStrategies()));

        log("data size");
        record("data_small_0.1x", evaluate(new WorkloadGenerator.Params(jobs, 48, 1, 0.1), 1, 0, baselineStrategies()));
        record("data_large_5x", evaluate(new WorkloadGenerator.Params(jobs, 48, 1, 5.0), 1, 0, baselineStrategies()));

        log("forecast uncertainty");
        for (double s : new double[]{0.10, 0.25, 0.50})
            record("uncertainty_sigma_" + s, evaluate(base, 1, s, baselineStrategies()));

        log("transfer energy intensity");
        for (double k : new double[]{0.001, 0.01, 0.06})
            record("transfer_energy_" + k + "_kwh_per_gb", evaluate(base, 1, 0, k, baselineStrategies()));

        log("pollutant ablation");
        Map<String, Strategy> abl = new LinkedHashMap<>();
        abl.put("Conventional", new Strategy.Conventional());
        abl.put("CarbonOnly", new Strategy.CarbonOnly());
        var active = world.activePollutants();
        for (String pollutant : List.of("CO2", "SO2", "NOX", "PM2.5")) {
            if (active.contains(pollutant)) {
                boolean c = pollutant.equals("CO2"), s = pollutant.equals("SO2");
                boolean n = pollutant.equals("NOX"), pm = pollutant.equals("PM2.5");
                String label = "Multi[" + pollutant + "]";
                abl.put(label, new Strategy.MultiImpact(Weights.withPollutants(c, s, n, pm), label));
            }
        }
        if (active.size() == 4) {
            abl.put("Multi[All4]", new Strategy.MultiImpact(Weights.defaults(), "Multi[All4]"));
        } else {
            System.out.println("Ablation restricted to globally available pollutants: " + active
                + ". Multi-pollutant ablation is not scientifically supported by current master coverage.");
        }
        record("ablation", evaluate(base, 1, 0, abl));

        log("normalization method");
        Map<String, Strategy> norm = new LinkedHashMap<>();
        norm.put("Conventional", new Strategy.Conventional());
        norm.put("CarbonOnly", new Strategy.CarbonOnly());
        // Keep the same active-pollutant-aware weights in both runs; vary normalization only.
        Strategy.MultiImpact activeMulti = (Strategy.MultiImpact) world.multiImpactStrategy();
        norm.put("Multi[minmax]", new Strategy.MultiImpact(activeMulti.weights(), "Multi[minmax]", Scorer.Normalization.MINMAX));
        norm.put("Multi[mean]", new Strategy.MultiImpact(activeMulti.weights(), "Multi[mean]", Scorer.Normalization.MEAN));
        record("normalization", evaluate(base, 1, 0, norm));

        log("environmental weight sensitivity");
        Map<String, Strategy> sens = new LinkedHashMap<>();
        sens.put("Conventional", new Strategy.Conventional());
        sens.put("CarbonOnly", new Strategy.CarbonOnly());
        for (double e : new double[]{0.2, 0.4, 0.6, 0.8, 0.9})
            sens.put("Multi[env=" + e + "]", new Strategy.MultiImpact(world.weightsForEnvShare(e), "Multi[env=" + e + "]"));
        record("weight_sensitivity", evaluate(base, 1, 0, sens));

        runs.close(); summary.close(); paired.close();
        System.out.println("Results written to " + outDir.toAbsolutePath());
    }

    private void log(String s) { System.out.println("Running: " + s + " (" + jobs + " jobs x " + seeds + " seeds)"); }

    private void record(String scenario, Map<String, List<RunMetrics>> res) {
        for (var e : res.entrySet())
            for (int i = 0; i < e.getValue().size(); i++)
                runs.println(scenario + "," + (i + 1) + "," + e.getKey() + "," + join(e.getValue().get(i).values()));

        for (var e : res.entrySet())
            for (int k = 0; k < RunMetrics.NAMES.length; k++) {
                double[] x = column(e.getValue(), k);
                if (!metricAvailable(k)) summary.println(scenario + "," + e.getKey() + "," + RunMetrics.NAMES[k] + ",NA,NA,NA," + x.length);
                else summary.println(scenario + "," + e.getKey() + "," + RunMetrics.NAMES[k] + "," + f(Stats.mean(x)) + "," + f(Stats.sd(x)) + "," + f(Stats.ci95Half(x)) + "," + x.length);
            }

        for (String ref : new String[]{"CarbonOnly", "Conventional"}) {
            if (!res.containsKey(ref)) continue;
            for (var e : res.entrySet()) {
                if (e.getKey().equals(ref) || e.getKey().equals("Conventional") || e.getKey().equals("CarbonOnly")) continue;
                for (int k = 0; k < RunMetrics.NAMES.length; k++) {
                    double[] a = column(e.getValue(), k), b = column(res.get(ref), k);
                    if (!metricAvailable(k)) {
                        paired.println(scenario + "," + e.getKey() + "," + ref + "," + RunMetrics.NAMES[k] + ",NA,NA,NA,NA,NA,NA,NA,NA,NA," + a.length);
                    } else {
                        Stats.Paired p = Stats.paired(a, b);
                        double mb = Stats.mean(b);
                        paired.println(scenario + "," + e.getKey() + "," + ref + "," + RunMetrics.NAMES[k] + "," + f(Stats.mean(a)) + "," + f(mb) + ","
                            + f(p.meanDiff()) + "," + f(mb == 0 ? 0 : p.meanDiff() / mb * 100) + "," + f(p.t()) + "," + p.df() + "," + f(p.p()) + ","
                            + f(p.ciLow()) + "," + f(p.ciHigh()) + "," + a.length);
                    }
                }
            }
        }
    }

    public static double[] column(List<RunMetrics> l, int k) { double[] x = new double[l.size()]; for (int i = 0; i < x.length; i++) x[i] = l.get(i).values()[k]; return x; }
    private String join(double[] v) {
        StringJoiner j = new StringJoiner(",");
        for (int i=0;i<v.length;i++) j.add(metricAvailable(i) ? f(v[i]) : "NA");
        return j.toString();
    }
    private boolean metricAvailable(int index) {
        String metric = RunMetrics.NAMES[index];
        return switch (metric) {
            case "co2_g" -> world.activePollutants().contains("CO2");
            case "so2_g" -> world.activePollutants().contains("SO2");
            case "nox_g" -> world.activePollutants().contains("NOX");
            case "pm25_g" -> world.activePollutants().contains("PM2.5");
            default -> true;
        };
    }
    static String f(double d) {
        if (Double.isNaN(d)) return "NaN";
        if (d != 0 && Math.abs(d) < 1e-4) return String.format(Locale.ROOT, "%.4e", d);
        return String.format(Locale.ROOT, "%.6f", d);
    }
}
