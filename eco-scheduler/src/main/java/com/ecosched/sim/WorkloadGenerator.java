package com.ecosched.sim;

import com.ecosched.model.Job;
import com.ecosched.model.Region;
import java.util.*;

/** Seeded synthetic workload. Same seed => identical jobs for every strategy. */
public final class WorkloadGenerator {
    /** slackFactor scales deadline slack; dataScale scales dataset size. */
    public record Params(int jobs, int arrivalSpanH, double slackFactor, double dataScale) {
        public static Params defaults(int jobs) { return new Params(jobs, 48, 1.0, 1.0); }
    }

    private static final int[] VCPUS = {2, 4, 8, 16, 32};

    public static List<Job> generate(Params p, long seed, List<Region> regions) {
        Random rnd = new Random(seed);
        List<Job> jobs = new ArrayList<>();
        for (int i = 0; i < p.jobs(); i++) {
            int vcpu = VCPUS[rnd.nextInt(VCPUS.length)];
            double mem = vcpu * (rnd.nextBoolean() ? 2 : 4);
            int dur = 1 + rnd.nextInt(6);
            double input = Math.round((1 + Math.exp(rnd.nextGaussian() * 1.0 + 3.0)) * p.dataScale() * 10) / 10.0; // median ~20 GB
            double output = Math.round(input * 0.1 * 10) / 10.0;
            int arrival = rnd.nextInt(p.arrivalSpanH());
            int slack = (int) Math.round((2 + rnd.nextDouble() * 22) * p.slackFactor());
            int deadline = arrival + dur + slack;
            Region home = regions.get(rnd.nextInt(regions.size()));
            Set<String> allowed = new LinkedHashSet<>();
            allowed.add(home.id());
            for (Region r : regions) if (!r.id().equals(home.id()) && rnd.nextDouble() < 0.7) allowed.add(r.id());
            double u = rnd.nextDouble();
            int security = u < 0.5 ? 1 : (u < 0.8 ? 2 : 3);
            int priority = 1 + rnd.nextInt(5);
            double maxCost = (vcpu * dur * 0.06 + input * 0.09) * (1.5 + rnd.nextDouble() * 1.5);
            double maxLatency = 100 + rnd.nextInt(150);
            jobs.add(new Job(i + 1, "job-" + (i + 1), vcpu, mem, dur, input, output, arrival, deadline,
                home.id(), allowed, security, priority, maxCost, maxLatency));
        }
        return jobs;
    }
}
