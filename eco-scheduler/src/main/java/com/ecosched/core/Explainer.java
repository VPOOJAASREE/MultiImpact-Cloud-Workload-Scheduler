package com.ecosched.core;

import com.ecosched.model.Job;
import java.util.List;
import java.util.Locale;

/** Builds a human-readable reason for a decision. */
public final class Explainer {
    private Explainer() {}

    public static String explain(Job job, Candidate chosen, List<Candidate> all) {
        return explain(job, chosen, all, java.util.Set.of("CO2", "SO2", "NOX", "PM2.5"));
    }

    public static String explain(Job job, Candidate chosen, List<Candidate> all, java.util.Set<String> activePollutants) {
        if (chosen == null) {
            StringBuilder sb = new StringBuilder("NO_FEASIBLE_SCHEDULE: every option was rejected. Reasons: ");
            all.stream().map(c -> c.rejectReason + "@" + c.region).distinct().limit(8).forEach(r -> sb.append(r).append(' '));
            return sb.toString().trim();
        }
        long feasible = all.stream().filter(Candidate::feasible).count();
        Candidate base = all.stream().filter(c -> c.feasible() && c.action == com.ecosched.model.Action.RUN).findFirst().orElse(null);
        StringBuilder sb = new StringBuilder(String.format(Locale.ROOT,
            "%s in %s starting slot %d (completes %d, deadline %d). %d of %d candidates were feasible.",
            chosen.action, chosen.region, chosen.start, chosen.completion, job.deadline(), feasible, all.size()));
        if (!Double.isNaN(chosen.score)) {
            sb.append(String.format(Locale.ROOT, " Score %.12f (lower is better). Normalized terms (0 = best, 1 = worst among feasible options): ", chosen.score));
            for (int k = 0; k < 7; k++) {
                boolean pollutant = k == 0 || k == 1 || k == 2 || k == 3;
                String pollutantName = switch (k) { case 0 -> "CO2"; case 1 -> "SO2"; case 2 -> "NOX"; case 3 -> "PM2.5"; default -> ""; };
                if (!pollutant || activePollutants.contains(pollutantName))
                    sb.append(String.format(Locale.ROOT, "%s %.8f, ", Candidate.TERMS[k], chosen.norm[k]));
            }
            if (activePollutants.size() < 4) sb.append("unavailable pollutant dimensions excluded, ");
            if (sb.length() >= 2) sb.setLength(sb.length() - 2);
            sb.append(".");
        }
        if (base != null && base != chosen) {
            var a = chosen.total(); var b = base.total();
            sb.append(" Versus running immediately at home: ");
            if (activePollutants.contains("CO2")) sb.append(String.format(Locale.ROOT, "CO2 %+.1f%%, ", pct(a.co2(), b.co2())));
            if (activePollutants.contains("SO2")) sb.append(String.format(Locale.ROOT, "SO2 %+.1f%%, ", pct(a.so2(), b.so2())));
            if (activePollutants.contains("NOX")) sb.append(String.format(Locale.ROOT, "NOx %+.1f%%, ", pct(a.nox(), b.nox())));
            if (activePollutants.contains("PM2.5")) sb.append(String.format(Locale.ROOT, "PM2.5 %+.1f%%, ", pct(a.pm25(), b.pm25())));
            sb.append(String.format(Locale.ROOT, "cost %+.1f%%.", pct(chosen.cost, base.cost)));
        } else if (base == null) {
            sb.append(" Running immediately at home was infeasible.");
        }
        return sb.toString();
    }

    private static double pct(double a, double b) { return b == 0 ? 0 : (a - b) / b * 100.0; }
}

