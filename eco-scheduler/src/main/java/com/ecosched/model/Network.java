package com.ecosched.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Symmetric inter-region bandwidth (Mbps) and latency (ms). */
public final class Network {
    private final Map<String, double[]> links = new HashMap<>();

    private static String key(String a, String b) { return a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a; }

    public void put(String a, String b, double bwMbps, double latMs) { links.put(key(a, b), new double[]{bwMbps, latMs}); }

    public double bandwidthMbps(String a, String b) { double[] l = links.get(key(a, b)); return l == null ? 0 : l[0]; }
    public double latencyMs(String a, String b) { double[] l = links.get(key(a, b)); return l == null ? Double.POSITIVE_INFINITY : l[1]; }

    /** Returns a copy with all bandwidths multiplied by k (used in scenarios). */
    public Network scaleBandwidth(double k) {
        Network n = new Network();
        for (var e : links.entrySet()) n.links.put(e.getKey(), new double[]{e.getValue()[0] * k, e.getValue()[1]});
        return n;
    }

    public static Network load(Path csv) throws IOException {
        Network n = new Network();
        boolean header = true;
        for (String line : Files.readAllLines(csv)) {
            if (line.isBlank()) continue;
            if (header) { header = false; continue; }
            String[] p = line.split(",");
            n.put(p[0].trim(), p[1].trim(), Double.parseDouble(p[2]), Double.parseDouble(p[3]));
        }
        return n;
    }
}
