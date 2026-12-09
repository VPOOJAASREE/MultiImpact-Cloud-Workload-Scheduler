package com.ecosched.env;

import com.ecosched.model.Emissions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Loads real or modeled factors from CSV: region,slot,co2,so2,nox,pm25,data_class
 * (grams per kWh). Slots repeat cyclically if the simulation is longer than the file.
 */
public final class CsvEnvData implements EnvData {
    private final Map<String, List<Emissions>> rows = new HashMap<>();
    private final Map<String, String> classes = new HashMap<>();

    public static CsvEnvData load(Path csv) throws IOException {
        CsvEnvData d = new CsvEnvData();
        Map<String, TreeMap<Integer, Emissions>> tmp = new HashMap<>();
        boolean header = true;
        for (String line : Files.readAllLines(csv)) {
            if (line.isBlank()) continue;
            if (header) { header = false; continue; }
            String[] p = line.split(",");
            String r = p[0].trim();
            double[] v = new double[4];
            for (int k = 0; k < 4; k++) {
                v[k] = Double.parseDouble(p[k + 2].trim());
                if (!Double.isFinite(v[k]) || v[k] < 0) throw new IOException("Invalid factor: " + line);
            }
            if (tmp.computeIfAbsent(r, k -> new TreeMap<>()).put(Integer.parseInt(p[1].trim()),
                    new Emissions(v[0], v[1], v[2], v[3])) != null) throw new IOException("Duplicate slot: " + line);
            d.classes.put(r, p.length > 6 ? p[6].trim() : "SOURCED");
        }
        for (var e : tmp.entrySet()) {
            var m = e.getValue();
            if (m.firstKey() != 0 || m.lastKey() != m.size() - 1) throw new IOException("Missing slots for " + e.getKey());
            d.rows.put(e.getKey(), new ArrayList<>(m.values()));
        }
        return d;
    }

    public boolean covers(String regionId) { return rows.containsKey(regionId); }
    @Override public Emissions factor(String regionId, int slot) { List<Emissions> l = rows.get(regionId); return l.get(slot % l.size()); }
    @Override public String dataClass(String regionId) { return classes.getOrDefault(regionId, "SOURCED"); }
}
