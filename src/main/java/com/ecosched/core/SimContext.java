package com.ecosched.core;

import com.ecosched.energy.EnergyModel;
import com.ecosched.model.Network;
import com.ecosched.model.Region;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Static world description shared by generator, simulator and server. */
public final class SimContext {
    private final List<Region> regions;
    private final Map<String, Region> byId = new LinkedHashMap<>();
    private final Network network;
    private final EnergyModel energy;
    private final int horizon;

    public SimContext(List<Region> regions, Network network, EnergyModel energy, int horizon) {
        this.regions = regions; this.network = network; this.energy = energy; this.horizon = horizon;
        for (Region r : regions) byId.put(r.id(), r);
    }
    public List<Region> regions() { return regions; }
    public Region region(String id) { return byId.get(id); }
    public Network network() { return network; }
    public EnergyModel energy() { return energy; }
    public int horizon() { return horizon; }
    public SimContext withEnergy(EnergyModel e) { return new SimContext(regions, network, e, horizon); }
    public SimContext withNetwork(Network n) { return new SimContext(regions, n, energy, horizon); }
}
