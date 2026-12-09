package com.ecosched.core;

import com.ecosched.env.EnvData;
import com.ecosched.model.Emissions;
import com.ecosched.model.Job;
import com.ecosched.model.Region;

/**
 * Single accounting rule used by EVERY strategy:
 *  - execution emissions = hourly energy x factor(region, hour), summed over the execution window
 *  - transfer emissions = transfer energy x average(factor(home, arrival), factor(dest, arrival)),
 *    counted once, inside the pollutant terms
 *  - cost = compute cost + egress cost (input leaves home, output leaves destination)
 */
public final class EmissionModel {
    private final SimContext ctx;
    public EmissionModel(SimContext ctx) { this.ctx = ctx; }

    public Emissions exec(Job job, Region r, int start, EnvData env) {
        double e = ctx.energy().hourlyKwh(job, r);
        double co2 = 0, so2 = 0, nox = 0, pm = 0;
        for (int t = start; t < start + job.durationH(); t++) {
            Emissions f = env.factor(r.id(), t);
            co2 += e * f.co2(); so2 += e * f.so2(); nox += e * f.nox(); pm += e * f.pm25();
        }
        return new Emissions(co2, so2, nox, pm);
    }

    public Emissions transfer(Job job, Region home, Region dest, EnvData env) {
        double kwh = ctx.energy().transferKwh(job.inputGb() + job.outputGb());
        Emissions a = env.factor(home.id(), job.arrival()), b = env.factor(dest.id(), job.arrival());
        return new Emissions(kwh * (a.co2() + b.co2()) / 2, kwh * (a.so2() + b.so2()) / 2,
                             kwh * (a.nox() + b.nox()) / 2, kwh * (a.pm25() + b.pm25()) / 2);
    }

    public double cost(Job job, Region home, Region dest) {
        double compute = job.vcpu() * job.durationH() * dest.pricePerVcpuHour();
        if (home.id().equals(dest.id())) return compute;
        return compute + job.inputGb() * home.egressPerGb() + job.outputGb() * dest.egressPerGb();
    }
}
