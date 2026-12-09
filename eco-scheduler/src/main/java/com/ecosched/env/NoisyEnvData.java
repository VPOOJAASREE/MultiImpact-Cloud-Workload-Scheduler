package com.ecosched.env;

import com.ecosched.model.Emissions;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Wraps an EnvData with multiplicative log-normal error, to model forecast uncertainty. */
public final class NoisyEnvData implements EnvData {
    private final EnvData base;
    private final Map<String, Emissions[]> table = new HashMap<>();

    public NoisyEnvData(EnvData base, List<String> regionIds, double sigma, long seed) {
        this.base = base;
        for (String id : regionIds) {
            Emissions[] arr = new Emissions[SyntheticEnvData.MAX_SLOTS];
            Random rnd = new Random(seed * 7919L + id.hashCode());
            for (int s = 0; s < arr.length; s++) {
                Emissions f = base.factor(id, s);
                arr[s] = new Emissions(f.co2() * Math.exp(sigma * rnd.nextGaussian()), f.so2() * Math.exp(sigma * rnd.nextGaussian()),
                                       f.nox() * Math.exp(sigma * rnd.nextGaussian()), f.pm25() * Math.exp(sigma * rnd.nextGaussian()));
            }
            table.put(id, arr);
        }
    }

    @Override public Emissions factor(String regionId, int slot) { return table.get(regionId)[slot % SyntheticEnvData.MAX_SLOTS]; }
    @Override public String dataClass(String regionId) { return base.dataClass(regionId) + "+NOISE"; }
}
