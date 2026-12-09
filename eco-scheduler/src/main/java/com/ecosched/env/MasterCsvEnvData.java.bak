package com.ecosched.env;

import com.ecosched.model.Emissions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Loads the Phase 2 long-format master table. Missing pollutant values are never
 * interpreted as zero: only pollutants present for EVERY configured region are
 * exposed to the scheduler. The current verified common coverage is CO2 only.
 *
 * Static annual factors are repeated over the simulator's hourly slots. This is
 * a modelling convenience, not an hourly grid-intensity forecast.
 */
public final class MasterCsvEnvData implements EnvData {
    private static final List<String> POLLUTANTS = List.of("CO2", "SO2", "NOX", "PM2.5");
    private final Map<String, Map<String, Double>> factors = new LinkedHashMap<>();
    private final Set<String> activePollutants = new LinkedHashSet<>();
    private final Map<String, String> years = new LinkedHashMap<>();

    public static MasterCsvEnvData load(Path csv, Collection<String> requiredRegions) throws IOException {
        MasterCsvEnvData d = new MasterCsvEnvData();
        List<String> lines = Files.readAllLines(csv);
        if (lines.isEmpty()) throw new IOException("Empty master environmental CSV: " + csv);
        String[] header = parseCsv(lines.get(0));
        Map<String,Integer> ix = new HashMap<>();
        for (int i=0;i<header.length;i++) ix.put(header[i].trim(), i);
        for (String col : List.of("region_id","pollutant","value","unit","data_year","data_status"))
            if (!ix.containsKey(col)) throw new IOException("Master CSV missing column: " + col);
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) continue;
            String[] p = parseCsv(line);
            String region = get(p, ix, "region_id");
            String pollutant = get(p, ix, "pollutant").toUpperCase(Locale.ROOT);
            String value = get(p, ix, "value");
            String status = get(p, ix, "data_status").toUpperCase(Locale.ROOT);
            if (!POLLUTANTS.contains(pollutant)) continue;
            if (!value.isBlank() && !status.equals("MISSING")) {
                if (!get(p,ix,"unit").equalsIgnoreCase("g/kWh"))
                    throw new IOException("Expected g/kWh for " + region + "/" + pollutant);
                double v;
                try { v = Double.parseDouble(value); }
                catch (NumberFormatException ex) { throw new IOException("Invalid factor: " + line, ex); }
                if (!Double.isFinite(v) || v < 0) throw new IOException("Negative/non-finite factor: " + line);
                Map<String,Double> byPollutant = d.factors.computeIfAbsent(region,k->new LinkedHashMap<>());
                if (byPollutant.put(pollutant,v)!=null) throw new IOException("Duplicate factor: " + region + "/" + pollutant);
                d.years.put(region + "|" + pollutant, get(p,ix,"data_year"));
            }
        }
        for (String region : requiredRegions)
            if (!d.factors.containsKey(region)) throw new IOException("No environmental factors for region " + region);
        for (String pollutant : POLLUTANTS) {
            boolean complete = requiredRegions.stream().allMatch(r -> d.factors.getOrDefault(r,Map.of()).containsKey(pollutant));
            if (complete) d.activePollutants.add(pollutant);
        }
        if (d.activePollutants.isEmpty()) throw new IOException("No pollutant has complete coverage across all regions.");
        return d;
    }


    private static String[] parseCsv(String line) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i=0;i<line.length();i++) {
            char c=line.charAt(i);
            if (c=='"') {
                if (quoted && i+1<line.length() && line.charAt(i+1)=='"') { current.append('"'); i++; }
                else quoted=!quoted;
            } else if (c==',' && !quoted) {
                fields.add(current.toString()); current.setLength(0);
            } else current.append(c);
        }
        if (quoted) throw new IOException("Unclosed CSV quote: " + line);
        fields.add(current.toString());
        return fields.toArray(String[]::new);
    }

    private static String get(String[] p, Map<String,Integer> ix, String name) throws IOException {
        int i=ix.get(name);
        if (i>=p.length) throw new IOException("Malformed master CSV row: " + String.join(",",p));
        return p[i].trim();
    }

    @Override public Set<String> activePollutants() { return Collections.unmodifiableSet(activePollutants); }
    public boolean isCompleteMultiPollutant() { return activePollutants.size()==4; }
    public String year(String region, String pollutant) { return years.getOrDefault(region+"|"+pollutant,""); }

    @Override public Emissions factor(String regionId, int slot) {
        Map<String,Double> m = factors.get(regionId);
        if (m==null) throw new IllegalArgumentException("Unknown region " + regionId);
        // Unsupported dimensions are internal placeholders only; their score weights are forced to zero.
        return new Emissions(value(m,"CO2"), activePollutants.contains("SO2")?value(m,"SO2"):0,
            activePollutants.contains("NOX")?value(m,"NOX"):0,
            activePollutants.contains("PM2.5")?value(m,"PM2.5"):0);
    }
    private static double value(Map<String,Double> m,String p) {
        Double v=m.get(p); if(v==null) throw new IllegalStateException("Missing active factor " + p); return v;
    }
    @Override public String dataClass(String regionId) { return "PHASE2_MASTER_STATIC_" + String.join("_",activePollutants); }
}
