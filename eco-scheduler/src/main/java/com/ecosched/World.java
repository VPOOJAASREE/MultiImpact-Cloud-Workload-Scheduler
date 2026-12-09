
package com.ecosched;

import com.ecosched.core.SimContext;
import com.ecosched.core.Strategy;
import com.ecosched.core.Weights;
import com.ecosched.energy.EnergyModel;
import com.ecosched.env.*;
import com.ecosched.model.Network;
import com.ecosched.model.Region;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class World {
    public static final int HORIZON = 168;
    public final SimContext ctx;
    public final EnvData env;
    public final List<String> regionIds = new ArrayList<>();

    public java.util.Set<String> activePollutants() {
        return env.activePollutants();
    }

    public Strategy multiImpactStrategy() {
        var p = activePollutants();
        return new Strategy.MultiImpact(Weights.withPollutants(
            p.contains("CO2"), p.contains("SO2"),
            p.contains("NOX"), p.contains("PM2.5")),
            "MultiImpact-AvailableFactors");
    }

    public Weights weightsForEnvShare(double share) {
        var p = activePollutants();
        int n = p.size();
        double envWeight = share / n;
        double rest = (1.0 - share) / 0.40;
        return new Weights(p.contains("CO2") ? envWeight : 0,
            p.contains("SO2") ? envWeight : 0,
            p.contains("NOX") ? envWeight : 0,
            p.contains("PM2.5") ? envWeight : 0,
            0.15 * rest, 0.15 * rest, 0.10 * rest);
    }

    public World(Path dataDir) throws IOException {
        this(dataDir, EnergyModel.defaults().kwhPerGbTransfer(), "master");
    }

    public World(Path dataDir, double kwhPerGb) throws IOException {
        this(dataDir, kwhPerGb, "master");
    }

    public World(Path dataDir, double kwhPerGb, String envDataset)
            throws IOException {

        List<Region> regions = new ArrayList<>();
        boolean header = true;

        for (String line : Files.readAllLines(dataDir.resolve("regions.csv"))) {
            if (line.isBlank()) continue;
            if (header) {
                header = false;
                continue;
            }

            String[] p = line.split(",");
            regions.add(new Region(p[0].trim(), p[1].trim(), p[2].trim(),
                Integer.parseInt(p[3].trim()),
                Integer.parseInt(p[4].trim()),
                Double.parseDouble(p[5]),
                Double.parseDouble(p[6]),
                Double.parseDouble(p[7]),
                Double.parseDouble(p[8]),
                Double.parseDouble(p[9]),
                p[10].trim()));
            regionIds.add(p[0].trim());
        }

        Network net = Network.load(dataDir.resolve("network.csv"));
        this.ctx = new SimContext(regions, net,
            EnergyModel.defaults().withTransfer(kwhPerGb), HORIZON);

        Path masterCsv = dataDir.resolve("processed")
            .resolve("environmental_factors.csv");
        Path hybridCsv = dataDir.resolve("processed")
            .resolve("environmental_factors_hybrid.csv");
        Path envCsv = dataDir.resolve("env_factors.csv");

        EnvData e;

        if ("hybrid".equalsIgnoreCase(envDataset)) {
            HybridCsvEnvData hybrid = new HybridCsvEnvData(hybridCsv);

            if (!hybrid.regions().containsAll(regionIds)) {
                throw new IOException(
                    "Hybrid CSV does not cover all simulation regions.");
            }

            e = hybrid;
            System.out.println(
                "Environmental source: HYBRID dataset (SOURCED + SYNTHETIC).");
            System.out.println(
                "WARNING: SYNTHETIC values are illustrative and for algorithm testing only.");
            System.out.println(
                "Active pollutants: " + hybrid.activePollutants());

        } else if ("master".equalsIgnoreCase(envDataset)) {
            if (Files.exists(masterCsv)) {
                MasterCsvEnvData master =
                    MasterCsvEnvData.load(masterCsv, regionIds);
                e = master;

                System.out.println(
                    "Environmental source: Phase 2 master CSV; active pollutants: "
                    + master.activePollutants());

                if (!master.isCompleteMultiPollutant()) {
                    System.out.println(
                        "WARNING: incomplete pollutant coverage. MultiImpact will score only globally complete pollutants; unavailable pollutant totals must not be interpreted as zero.");
                }

            } else if (Files.exists(envCsv)) {
                CsvEnvData csv = CsvEnvData.load(envCsv);

                if (regionIds.stream().allMatch(csv::covers)) {
                    e = csv;
                } else {
                    throw new IOException(
                        "env_factors.csv does not cover all regions.");
                }

            } else {
                e = new SyntheticEnvData(regionIds, 42);
            }

        } else {
            throw new IllegalArgumentException(
                "Unknown env-dataset: " + envDataset
                + ". Use master or hybrid.");
        }

        this.env = e;
    }
}
