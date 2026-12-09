package com.ecosched.env;

import com.ecosched.model.Emissions;

/** Source of grid emission factors in grams per kWh. */
public interface EnvData {
    Emissions factor(String regionId, int slot);
    /** SOURCED, MODELED or SYNTHETIC. */
    String dataClass(String regionId);
    /** Pollutants with valid coverage for the active data source. */
    default java.util.Set<String> activePollutants() { return java.util.Set.of("CO2", "SO2", "NOX", "PM2.5"); }
}
