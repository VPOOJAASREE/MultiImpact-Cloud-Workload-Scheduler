package com.ecosched.core;

/** Weights of the multi-impact score. Should sum to 1. */
public record Weights(double co2, double so2, double nox, double pm25, double cost, double delay, double transfer) {

    public static Weights defaults() { return new Weights(0.15, 0.15, 0.15, 0.15, 0.15, 0.15, 0.10); }

    public double[] asArray() { return new double[]{co2, so2, nox, pm25, cost, delay, transfer}; }
    public double sum() { return co2 + so2 + nox + pm25 + cost + delay + transfer; }

    /** Keeps the default total environmental weight (0.6) but spreads it over the chosen pollutants only. */
    public static Weights withPollutants(boolean useCo2, boolean useSo2, boolean useNox, boolean usePm) {
        int n = (useCo2 ? 1 : 0) + (useSo2 ? 1 : 0) + (useNox ? 1 : 0) + (usePm ? 1 : 0);
        double w = 0.6 / n;
        return new Weights(useCo2 ? w : 0, useSo2 ? w : 0, useNox ? w : 0, usePm ? w : 0, 0.15, 0.15, 0.10);
    }

    /** Total environmental share e (split equally over 4 pollutants); the rest keeps the 15:15:10 ratio. */
    public static Weights withEnvShare(double e) {
        double rest = 1 - e, f = rest / 0.40;
        return new Weights(e / 4, e / 4, e / 4, e / 4, 0.15 * f, 0.15 * f, 0.10 * f);
    }
}
