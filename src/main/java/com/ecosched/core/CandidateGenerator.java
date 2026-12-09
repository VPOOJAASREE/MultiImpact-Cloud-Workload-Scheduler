package com.ecosched.core;

import com.ecosched.env.EnvData;
import com.ecosched.model.*;
import java.util.ArrayList;
import java.util.List;

/** Enumerates RUN / WAIT / TRANSFER candidates and marks infeasible ones with a reason. */
public final class CandidateGenerator {
    private final SimContext ctx;
    private final EmissionModel model;

    public CandidateGenerator(SimContext ctx) { this.ctx = ctx; this.model = new EmissionModel(ctx); }
    public EmissionModel model() { return model; }

    public List<Candidate> generate(Job job, CapacityTimeline tl, EnvData env) {
        Region home = ctx.region(job.homeRegion());
        List<Candidate> out = new ArrayList<>();
        int dur = job.durationH();

        for (Region r : ctx.regions()) {
            boolean isHome = r.id().equals(home.id());
            double bw = isHome ? Double.POSITIVE_INFINITY : ctx.network().bandwidthMbps(home.id(), r.id());
            double tHours = isHome ? 0 : (bw > 0 ? job.inputGb() * 8000.0 / bw / 3600.0 : 0);
            double tGb = isHome ? 0 : job.inputGb() + job.outputGb();
            double done = isHome || !(bw > 0) ? job.arrival() : tl.linkFinish(home.id(), r.id(), job.arrival(), tHours);
            int earliest = Double.isInfinite(done) ? ctx.horizon() : (int) Math.ceil(done - 1e-9);
            // Output must be back home by the deadline.
            int outH = isHome || !(bw > 0) ? 0 : (int) Math.ceil(job.outputGb() * 8000.0 / bw / 3600.0 - 1e-9);
            int latest = Math.min(job.deadline() - dur - outH, ctx.horizon() - dur);
            Action baseAction = isHome ? Action.RUN : Action.TRANSFER;
            double cost = model.cost(job, home, r);

            String reject = null;
            if (!job.allowed().contains(r.id())) reject = "REGION_NOT_ALLOWED";
            else if (r.clearance() < job.securityLevel()) reject = "SECURITY_CLEARANCE";
            else if (!isHome && !(bw > 0)) reject = "NO_NETWORK_PATH";
            else if (!isHome && ctx.network().latencyMs(home.id(), r.id()) > job.maxLatencyMs()) reject = "LATENCY_LIMIT";
            else if (cost > job.maxCost() + 1e-9) reject = "COST_LIMIT";
            else if (earliest > latest) reject = "DEADLINE";
            if (reject != null) {
                Candidate c = new Candidate(baseAction, r.id(), earliest, earliest + dur + outH, tGb, tHours,
                    Emissions.ZERO, Emissions.ZERO, 0, 0, cost);
                c.rejectReason = reject;
                out.add(c);
                continue;
            }

            Emissions tEm = isHome ? Emissions.ZERO : model.transfer(job, home, r, env);
            double eT = isHome ? 0 : ctx.energy().transferKwh(tGb);
            double eExec = ctx.energy().hourlyKwh(job, r) * dur;
            for (int s = earliest; s <= latest; s++) {
                Action a = isHome ? (s == job.arrival() ? Action.RUN : Action.WAIT) : Action.TRANSFER;
                Candidate c = new Candidate(a, r.id(), s, s + dur + outH, tGb, tHours, model.exec(job, r, s, env), tEm, eExec, eT, cost);
                if (!tl.fits(r, s, dur, job.vcpu(), job.memGb())) c.rejectReason = "CAPACITY";
                out.add(c);
            }
        }
        return out;
    }
}
