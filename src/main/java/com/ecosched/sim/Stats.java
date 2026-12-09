package com.ecosched.sim;

/** Descriptive statistics and a paired Student t-test implemented without external libraries. */
public final class Stats {
    private Stats() {}

    public record Paired(double meanDiff, double t, int df, double p, double ciLow, double ciHigh) { }

    public static double mean(double[] x) { double s = 0; for (double v : x) s += v; return x.length == 0 ? 0 : s / x.length; }

    public static double sd(double[] x) {
        if (x.length < 2) return 0;
        double m = mean(x), s = 0;
        for (double v : x) s += (v - m) * (v - m);
        return Math.sqrt(s / (x.length - 1));
    }

    /** Two-sided 95% half-width of the mean: tCrit * sd / sqrt(n). */
    public static double ci95Half(double[] x) { return x.length < 2 ? 0 : tCritical(x.length - 1) * sd(x) / Math.sqrt(x.length); }

    /** Paired test of (a - b). */
    public static Paired paired(double[] a, double[] b) {
        int n = a.length;
        double[] d = new double[n];
        for (int i = 0; i < n; i++) d[i] = a[i] - b[i];
        double md = mean(d), sd = sd(d);
        int df = n - 1;
        if (n < 2) return new Paired(md, Double.NaN, df, Double.NaN, Double.NaN, Double.NaN);
        if (sd == 0) return new Paired(md, Double.NaN, df, md == 0 ? 1.0 : Double.NaN, md, md);
        double se = sd / Math.sqrt(n), t = md / se;
        // Evaluate the two-sided tail directly; 2*(1-CDF) loses precision for large |t|.
        double tailX = df / (df + t * t);
        double p = ibeta(df / 2.0, 0.5, tailX);
        double h = tCritical(df) * se;
        return new Paired(md, t, df, Math.max(0, Math.min(1, p)), md - h, md + h);
    }

    public static double tCdf(double t, int df) {
        double x = df / (df + t * t);
        double tail = 0.5 * ibeta(df / 2.0, 0.5, x);
        return t > 0 ? 1 - tail : tail;
    }

    public static double tCritical(int df) {
        double lo = 0, hi = 100;
        for (int i = 0; i < 200; i++) { double mid = (lo + hi) / 2; if (tCdf(mid, df) < 0.975) lo = mid; else hi = mid; }
        return (lo + hi) / 2;
    }

    private static double ibeta(double a, double b, double x) {
        if (x <= 0) return 0;
        if (x >= 1) return 1;
        double bt = Math.exp(lgamma(a + b) - lgamma(a) - lgamma(b) + a * Math.log(x) + b * Math.log(1 - x));
        if (x < (a + 1) / (a + b + 2)) return bt * betacf(a, b, x) / a;
        return 1 - bt * betacf(b, a, 1 - x) / b;
    }

    private static double betacf(double a, double b, double x) {
        final double tiny = 1e-300;
        double qab = a + b, qap = a + 1, qam = a - 1, c = 1, d = 1 - qab * x / qap;
        if (Math.abs(d) < tiny) d = tiny;
        d = 1 / d;
        double h = d;
        for (int m = 1; m <= 500; m++) {
            int m2 = 2 * m;
            double aa = m * (b - m) * x / ((qam + m2) * (a + m2));
            d = 1 + aa * d; if (Math.abs(d) < tiny) d = tiny;
            c = 1 + aa / c; if (Math.abs(c) < tiny) c = tiny;
            d = 1 / d; h *= d * c;
            aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2));
            d = 1 + aa * d; if (Math.abs(d) < tiny) d = tiny;
            c = 1 + aa / c; if (Math.abs(c) < tiny) c = tiny;
            d = 1 / d;
            double del = d * c; h *= del;
            if (Math.abs(del - 1) < 1e-14) break;
        }
        return h;
    }

    private static double lgamma(double x) {
        double[] cof = {76.18009172947146, -86.50532032941677, 24.01409824083091, -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5};
        double y = x, tmp = x + 5.5;
        tmp -= (x + 0.5) * Math.log(tmp);
        double ser = 1.000000000190015;
        for (double c : cof) ser += c / ++y;
        return -tmp + Math.log(2.5066282746310005 * ser / x);
    }
}
