package com.ecosched.sim;

import com.ecosched.core.*;
import com.ecosched.env.EnvData;
import com.ecosched.model.*;
import java.util.*;

/**
 * Runs a workload through a strategy. Decisions use decisionEnv (what the scheduler believes);
 * emissions are ACCOUNTED with trueEnv, identically for every strategy.
 */
public final class Simulator {
    private final SimContext ctx;
    private final CandidateGenerator gen;

    public Simulator(SimContext ctx) { this.ctx = ctx; this.gen = new CandidateGenerator(ctx); }

    public RunResult run(List<Job> jobs, Strategy strategy, EnvData decisionEnv, EnvData trueEnv, boolean explain) {
        CapacityTimeline tl = new CapacityTimeline(ctx);
        List<Job> order = new ArrayList<>(jobs);
        order.sort(Comparator.comparingInt(Job::arrival).thenComparing(Comparator.comparingInt(Job::priority).reversed()).thenComparingInt(Job::id));

        RunMetrics m = new RunMetrics();
        List<Decision> decisions = new ArrayList<>();
        double completionSum = 0; long nanos = 0; int deadlineMet = 0;

        for (Job job : order) {
            long t0 = System.nanoTime();
            List<Candidate> all = gen.generate(job, tl, decisionEnv);
            List<Candidate> feasible = new ArrayList<>();
            for (Candidate c : all) if (c.feasible()) feasible.add(c);
            Candidate chosen = strategy.choose(job, feasible);
            nanos += System.nanoTime() - t0;

            if (chosen == null) {
                m.infeasible++;
                decisions.add(new Decision(job.id(), strategy.name(), "NO_FEASIBLE_SCHEDULE", null, null, -1, -1,
                    Emissions.ZERO, 0, 0, 0, explain ? Explainer.explain(job, null, all, decisionEnv.activePollutants()) : ""));
                continue;
            }
            Region home = ctx.region(job.homeRegion()), dest = ctx.region(chosen.region);
            tl.commit(dest, chosen.start, job.durationH(), job.vcpu(), job.memGb());

            if (chosen.action == Action.TRANSFER)
                tl.reserveLink(home.id(), dest.id(), job.arrival(), chosen.transferHours);

            Emissions ex = gen.model().exec(job, dest, chosen.start, trueEnv);
            boolean moved = chosen.action == Action.TRANSFER;
            Emissions tr = moved ? gen.model().transfer(job, home, dest, trueEnv) : Emissions.ZERO;
            Emissions total = ex.plus(tr);

            m.co2 += total.co2(); m.so2 += total.so2(); m.nox += total.nox(); m.pm25 += total.pm25();
            m.cost += chosen.cost; m.transferGb += chosen.transferGb; m.transferKwh += chosen.energyTransferKwh;
            m.scheduled++;
            if (chosen.completion <= job.deadline()) deadlineMet++;
            completionSum += chosen.completion - job.arrival();
            switch (chosen.action) { case RUN -> m.nRun++; case WAIT -> m.nWait++; case TRANSFER -> m.nTransfer++; }

            decisions.add(new Decision(job.id(), strategy.name(), "SCHEDULED", chosen.action, chosen.region, chosen.start,
                chosen.completion, total, chosen.cost, chosen.transferGb, feasible.size(),
                explain ? Explainer.explain(job, chosen, all, decisionEnv.activePollutants()) : ""));
        }
        m.deadlineMetRatio = jobs.isEmpty() ? 1 : (double) deadlineMet / jobs.size();
        m.meanCompletionH = m.scheduled == 0 ? 0 : completionSum / m.scheduled;
        m.utilization = tl.utilization();
        m.schedMs = nanos / 1e6;
        return new RunResult(strategy.name(), m, decisions);
    }
}
