package com.ecosched.core;

import com.ecosched.model.Region;
import java.util.HashMap;
import java.util.Map;

/** Tracks vCPU and memory already committed in each region for every hourly slot. */
public final class CapacityTimeline {
    private final Map<String, double[]> cpu = new HashMap<>();
    private final Map<String, double[]> mem = new HashMap<>();
    private final SimContext ctx;
    private double usedVcpuHours = 0;

    public CapacityTimeline(SimContext ctx) {
        this.ctx = ctx;
        for (Region r : ctx.regions()) { cpu.put(r.id(), new double[ctx.horizon() + 1]); mem.put(r.id(), new double[ctx.horizon() + 1]); }
    }

    public boolean fits(Region r, int start, int dur, int vcpu, double memGb) {
        if (start < 0 || start + dur > ctx.horizon()) return false;
        double[] c = cpu.get(r.id()), m = mem.get(r.id());
        for (int t = start; t < start + dur; t++)
            if (c[t] + vcpu > r.vcpuCapacity() + 1e-9 || m[t] + memGb > r.memCapacityGb() + 1e-9) return false;
        return true;
    }

    public void commit(Region r, int start, int dur, int vcpu, double memGb) {
        double[] c = cpu.get(r.id()), m = mem.get(r.id());
        for (int t = start; t < start + dur; t++) { c[t] += vcpu; m[t] += memGb; }
        usedVcpuHours += (double) vcpu * dur;
    }

    /** Hours already used on each link in each slot (0..1). Transfers share a link first come, first served. */
    private final Map<String, double[]> link = new HashMap<>();

    private static String linkKey(String a, String b) { return a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a; }

    /** Time (hours) at which a transfer needing 'hours' of link time would finish; infinity if beyond the horizon. */
    public double linkFinish(String a, String b, int from, double hours) { return fill(a, b, from, hours, false); }

    public void reserveLink(String a, String b, int from, double hours) { fill(a, b, from, hours, true); }

    private double fill(String a, String b, int from, double hours, boolean commit) {
        if (hours <= 0) return from;
        double[] used = link.computeIfAbsent(linkKey(a, b), k -> new double[ctx.horizon()]);
        double left = hours;
        for (int s = from; s < ctx.horizon(); s++) {
            double take = Math.min(left, 1 - used[s]);
            if (take <= 0) continue;
            double end = s + used[s] + take;
            if (commit) used[s] += take;
            left -= take;
            if (left <= 1e-9) return end;
        }
        return Double.POSITIVE_INFINITY;
    }

    public double utilization() {
        double cap = 0;
        for (Region r : ctx.regions()) cap += (double) r.vcpuCapacity() * ctx.horizon();
        return usedVcpuHours / cap;
    }
}
