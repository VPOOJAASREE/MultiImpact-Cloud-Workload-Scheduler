package com.ecosched.model;

/** Modeled emissions in grams for the four pollutants. */
public record Emissions(double co2, double so2, double nox, double pm25) {
    public static final Emissions ZERO = new Emissions(0, 0, 0, 0);
    public Emissions plus(Emissions o) { return new Emissions(co2 + o.co2, so2 + o.so2, nox + o.nox, pm25 + o.pm25); }
    public Emissions times(double k) { return new Emissions(co2 * k, so2 * k, nox * k, pm25 * k); }
}
