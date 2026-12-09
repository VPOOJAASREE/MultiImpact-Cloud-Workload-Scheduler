package com.ecosched.core;

import com.ecosched.model.Job;
import java.util.Comparator;
import java.util.List;

/** A scheduling policy: picks one candidate from the feasible set (or null if empty). */
public interface Strategy {
    String name();
    Candidate choose(Job job, List<Candidate> feasible);

    static int rank(Candidate c) { return c.action.ordinal(); }

    /** Baseline 1: earliest feasible start, preferring the data's home region (RUN > WAIT > TRANSFER), then cheapest. */
    final class Conventional implements Strategy {
        public String name() { return "Conventional"; }
        public Candidate choose(Job job, List<Candidate> f) {
            return f.stream().min(Comparator.<Candidate>comparingInt(c -> c.start)
                .thenComparingInt(Strategy::rank).thenComparingDouble(c -> c.cost)
                .thenComparing(c -> c.region)).orElse(null);
        }
    }

    /** Baseline 2: lowest CO2 only (ties: earlier completion, cheaper). */
    final class CarbonOnly implements Strategy {
        public String name() { return "CarbonOnly"; }
        public Candidate choose(Job job, List<Candidate> f) {
            return f.stream().min(Comparator.<Candidate>comparingDouble(c -> c.total().co2())
                .thenComparingInt(c -> c.completion).thenComparingDouble(c -> c.cost)
                .thenComparing(c -> c.region)).orElse(null);
        }
    }

    /** Proposed: lowest weighted normalized multi-impact score. */
    final class MultiImpact implements Strategy {
        private final Weights w; private final String label; private final Scorer.Normalization mode;
        public MultiImpact(Weights w, String label, Scorer.Normalization mode) { this.w = w; this.label = label; this.mode = mode; }
        public MultiImpact(Weights w, String label) { this(w, label, Scorer.Normalization.MINMAX); }
        public MultiImpact() { this(Weights.defaults(), "MultiImpact"); }
        public String name() { return label; }
        public Weights weights() { return w; }
        public Candidate choose(Job job, List<Candidate> f) {
            if (f.isEmpty()) return null;
            Scorer.score(f, job, w, mode);
            return f.stream().min(Comparator.<Candidate>comparingDouble(c -> c.score)
                .thenComparingInt(c -> c.completion).thenComparingDouble(c -> c.cost)
                .thenComparing(c -> c.region)).orElse(null);
        }
    }
}
