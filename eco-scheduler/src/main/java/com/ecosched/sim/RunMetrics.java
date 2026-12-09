package com.ecosched.sim;

/** Aggregate results of running one strategy over one workload. */
public final class RunMetrics {
    public static final String[] NAMES = {"co2_g", "so2_g", "nox_g", "pm25_g", "cost_usd", "deadline_met_ratio",
        "mean_completion_h", "transfer_gb", "transfer_kwh", "utilization", "sched_ms",
        "scheduled_jobs", "infeasible_jobs", "n_run", "n_wait", "n_transfer"};

    public double co2, so2, nox, pm25, cost, deadlineMetRatio, meanCompletionH, transferGb, transferKwh,
        utilization, schedMs, scheduled, infeasible, nRun, nWait, nTransfer;

    public double[] values() {
        return new double[]{co2, so2, nox, pm25, cost, deadlineMetRatio, meanCompletionH, transferGb, transferKwh,
            utilization, schedMs, scheduled, infeasible, nRun, nWait, nTransfer};
    }
    public static int indexOf(String name) { for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return i; return -1; }
}
