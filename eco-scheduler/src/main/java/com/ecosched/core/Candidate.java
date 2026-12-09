package com.ecosched.core;

import com.ecosched.model.Action;
import com.ecosched.model.Emissions;

/** One possible (action, region, start slot) choice for a job. */
public final class Candidate {
    public static final String[] TERMS = {"CO2", "SO2", "NOx", "PM2.5", "Cost", "Delay", "Transfer"};

    public final Action action;
    public final String region;
    public final int start, completion;
    public final double transferGb, transferHours;
    public final Emissions execEm, transferEm;
    public final double energyExecKwh, energyTransferKwh, cost;
    /** null when feasible, otherwise the reason it was rejected. */
    public String rejectReason;
    public final double[] norm = new double[7];
    public double score = Double.NaN;

    public Candidate(Action action, String region, int start, int completion, double transferGb, double transferHours,
                     Emissions execEm, Emissions transferEm, double energyExecKwh, double energyTransferKwh, double cost) {
        this.action = action; this.region = region; this.start = start; this.completion = completion;
        this.transferGb = transferGb; this.transferHours = transferHours;
        this.execEm = execEm; this.transferEm = transferEm;
        this.energyExecKwh = energyExecKwh; this.energyTransferKwh = energyTransferKwh; this.cost = cost;
    }

    public Emissions total() { return execEm.plus(transferEm); }
    public boolean feasible() { return rejectReason == null; }
}
