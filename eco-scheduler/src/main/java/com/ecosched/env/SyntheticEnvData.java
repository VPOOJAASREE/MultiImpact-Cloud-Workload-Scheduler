package com.ecosched.env;

import com.ecosched.model.Emissions;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * SYNTHETIC illustrative emission factors (g/kWh) with a daily cycle and seeded noise.
 * These are NOT measurements. They exist so the scheduler can run end to end.
 * Replace with real data via CsvEnvData (see README) before drawing research conclusions.
 */
public final class SyntheticEnvData implements EnvData {
    public static final int MAX_SLOTS = 336;
    // region -> {co2, so2, nox, pm25, amplitude, peakLocalHour, utcOffset}
    private static final Map<String, double[]> PARAMS = Map.of(
        "ap-south-1",     new double[]{700, 2.50, 2.00, 0.250, 0.12, 20, 5.5},
        "ap-southeast-1", new double[]{410, 0.02, 0.35, 0.020, 0.06, 19, 8},
        "ap-northeast-1", new double[]{480, 0.40, 0.45, 0.040, 0.15, 19, 9},
        "eu-central-1",   new double[]{350, 0.55, 0.45, 0.055, 0.25, 18, 1},
        "us-east-1",      new double[]{380, 0.30, 0.25, 0.030, 0.15, 17, -5});
    private static final double[] AMP_MULT = {1.0, 1.3, 0.8, 1.1};
    private static final double[] PEAK_SHIFT = {0, 1, -1, 2};

    private final Map<String, Emissions[]> table = new HashMap<>();

    public SyntheticEnvData(List<String> regionIds, long seed) {
        for (String id : regionIds) {
            double[] p = PARAMS.getOrDefault(id, new double[]{450, 0.5, 0.5, 0.05, 0.1, 18, 0});
            Emissions[] arr = new Emissions[MAX_SLOTS];
            SplittableRandom rnd = new SplittableRandom(seed * 1_000_003L + id.hashCode());
            for (int s = 0; s < MAX_SLOTS; s++) {
                double local = (((s + p[6]) % 24) + 24) % 24;
                double[] v = new double[4];
                for (int k = 0; k < 4; k++) {
                    double cyc = 1 + p[4] * AMP_MULT[k] * Math.cos(2 * Math.PI * (local - (p[5] + PEAK_SHIFT[k])) / 24.0);
                    double noise = 1 + 0.05 * (rnd.nextDouble() * 2 - 1);
                    v[k] = p[k] * cyc * noise;
                }
                arr[s] = new Emissions(v[0], v[1], v[2], v[3]);
            }
            table.put(id, arr);
        }
    }

    @Override public Emissions factor(String regionId, int slot) { return table.get(regionId)[slot % MAX_SLOTS]; }
    @Override public String dataClass(String regionId) { return "SYNTHETIC"; }
}
