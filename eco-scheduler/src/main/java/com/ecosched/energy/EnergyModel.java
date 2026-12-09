package com.ecosched.energy;

import com.ecosched.model.Job;
import com.ecosched.model.Region;

/**
 * Simple documented power model (all values are configurable ASSUMPTIONS):
 * Network transfer energy (kWh/GB) is highly uncertain in the literature, so it is an explicit knob
 * (see the transfer_energy_* experiments).
 * P = vcpu * (idle + util * (max - idle)) + memGb * wPerGbMem, scaled by the region PUE.
 */
public record EnergyModel(double idleWPerVcpu, double maxWPerVcpu, double utilization,
                          double wPerGbMem, double kwhPerGbTransfer) {

    public static EnergyModel defaults() { return new EnergyModel(1.0, 4.0, 0.6, 0.4, 0.01); }
    public EnergyModel withTransfer(double kwhPerGb) { return new EnergyModel(idleWPerVcpu, maxWPerVcpu, utilization, wPerGbMem, kwhPerGb); }

    /** Facility energy per hour of execution, in kWh. */
    public double hourlyKwh(Job j, Region r) {
        double watts = j.vcpu() * (idleWPerVcpu + utilization * (maxWPerVcpu - idleWPerVcpu)) + j.memGb() * wPerGbMem;
        return watts / 1000.0 * r.pue();
    }

    public double transferKwh(double gb) { return gb * kwhPerGbTransfer; }
}
