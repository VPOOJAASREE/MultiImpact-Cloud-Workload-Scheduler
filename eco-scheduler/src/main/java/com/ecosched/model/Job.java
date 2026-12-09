package com.ecosched.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** A workload. Times are integer hourly slots (slot 0 = 00:00 UTC of simulation day 0). */
public record Job(int id, String name, int vcpu, double memGb, int durationH,
                  double inputGb, double outputGb, int arrival, int deadline,
                  String homeRegion, Set<String> allowed, int securityLevel,
                  int priority, double maxCost, double maxLatencyMs) {

    /** Hours of flexibility between arrival and the latest possible finish. */
    public int windowH() { return Math.max(1, deadline - arrival - durationH); }

    public List<String> validate(Set<String> knownRegions) {
        List<String> e = new ArrayList<>();
        if (name == null || name.isBlank()) e.add("name is required");
        if (vcpu <= 0) e.add("vcpu must be > 0");
        if (memGb <= 0) e.add("memGb must be > 0");
        if (durationH < 1) e.add("durationH must be >= 1");
        if (inputGb < 0 || outputGb < 0) e.add("data sizes must be >= 0");
        if (arrival < 0) e.add("arrival must be >= 0");
        if (deadline < arrival + durationH) e.add("deadline must allow at least the job duration");
        if (!knownRegions.contains(homeRegion)) e.add("unknown home region: " + homeRegion);
        if (allowed == null || allowed.isEmpty()) e.add("at least one allowed region is required");
        else for (String r : allowed) if (!knownRegions.contains(r)) e.add("unknown allowed region: " + r);
        if (securityLevel < 1 || securityLevel > 3) e.add("securityLevel must be 1..3");
        if (priority < 1 || priority > 5) e.add("priority must be 1..5");
        if (maxCost <= 0) e.add("maxCost must be > 0");
        if (maxLatencyMs <= 0) e.add("maxLatencyMs must be > 0");
        return e;
    }
}
