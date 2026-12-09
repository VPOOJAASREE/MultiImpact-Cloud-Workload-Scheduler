package com.ecosched.core;

import com.ecosched.model.Job;
import java.util.List;

/**
 * Per-job normalization of the seven score terms (CO2, SO2, NOx, PM2.5, Cost, Delay, Transfer volume),
 * computed over the job's FEASIBLE candidates only:
 *  - MINMAX (default): (v - min) / (max - min), or 0 if all candidates are equal. Every term spans 0..1,
 *    so a weight means the same thing for every term.
 *  - MEAN: v / mean(v), or 0 if the mean is 0. Unitless but sensitive to outlier candidates
 *    (e.g. a few huge-data TRANSFER options inflate the mean and flatten differences among the rest).
 * Delay = (start - arrival) hours, including time spent moving input data.
 * Emissions of data transfer are already inside the pollutant terms; the Transfer term covers only the
 * non-emission overhead (GB moved), so nothing is double counted.
 */
public final class Scorer {
    public enum Normalization { MINMAX, MEAN }
    private Scorer() {}

    public static void score(List<Candidate> feasible, Job job, Weights w) { score(feasible, job, w, Normalization.MINMAX); }

    public static void score(List<Candidate> feasible, Job job, Weights w, Normalization mode) {
        if (feasible.isEmpty()) return;
        int n = feasible.size();
        double[][] raw = new double[n][7];
        for (int i = 0; i < n; i++) {
            Candidate c = feasible.get(i);
            var e = c.total();
            raw[i] = new double[]{e.co2(), e.so2(), e.nox(), e.pm25(), c.cost, c.start - job.arrival(), c.transferGb};
        }
        double[] wa = w.asArray();
        for (int k = 0; k < 7; k++) {
            double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY, sum = 0;
            for (int i = 0; i < n; i++) { min = Math.min(min, raw[i][k]); max = Math.max(max, raw[i][k]); sum += raw[i][k]; }
            double mean = sum / n;
            for (int i = 0; i < n; i++) {
                double v = raw[i][k];
                feasible.get(i).norm[k] = mode == Normalization.MINMAX
                    ? (max - min > 1e-12 ? (v - min) / (max - min) : 0)
                    : (mean > 1e-12 ? v / mean : 0);
            }
        }
        for (Candidate c : feasible) {
            double s = 0;
            for (int k = 0; k < 7; k++) s += wa[k] * c.norm[k];
            c.score = s;
        }
    }
}
