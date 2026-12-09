
package com.ecosched.env;

import com.ecosched.model.Emissions;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads the long-format hybrid environmental dataset.
 *
 * SOURCED rows retain their source classification.
 * SYNTHETIC rows are illustrative values for algorithm testing only.
 *
 * This class does not treat synthetic values as measured emissions data.
 */
public class HybridCsvEnvData implements EnvData {

    private static final List<String> POLLUTANTS =
            List.of("CO2", "SO2", "NOX", "PM2.5");

    private final Map<String, Map<String, Double>> factors =
            new LinkedHashMap<>();

    private final Map<String, Map<String, String>> classifications =
            new LinkedHashMap<>();

    private final Set<String> activePollutants =
            new LinkedHashSet<>(POLLUTANTS);

    public HybridCsvEnvData(Path csvPath) throws IOException {
        load(csvPath);
    }

    private void load(Path csvPath) throws IOException {
        if (!Files.exists(csvPath)) {
            throw new IOException("Hybrid CSV file not found: " + csvPath);
        }

        List<String> lines =
                Files.readAllLines(csvPath, StandardCharsets.UTF_8);

        if (lines.isEmpty()) {
            throw new IOException("Hybrid CSV file is empty: " + csvPath);
        }

        List<String> headers = parseCsvLine(lines.get(0));

        if (!headers.isEmpty()) {
            headers.set(0, headers.get(0).replace("\uFEFF", ""));
        }

        Map<String, Integer> columns = new LinkedHashMap<>();

        for (int i = 0; i < headers.size(); i++) {
            columns.put(headers.get(i).trim(), i);
        }

        String[] requiredColumns = {
                "region_id",
                "pollutant",
                "value",
                "unit",
                "data_status",
                "source_id",
                "data_classification",
                "methodology_id"
        };

        for (String column : requiredColumns) {
            if (!columns.containsKey(column)) {
                throw new IOException(
                        "Missing required CSV column: " + column);
            }
        }

        for (int lineNumber = 1; lineNumber < lines.size(); lineNumber++) {
            String line = lines.get(lineNumber);

            if (line.isBlank()) {
                continue;
            }

            List<String> values = parseCsvLine(line);

            String region = get(values, columns, "region_id");
            String pollutant = get(values, columns, "pollutant");
            String valueText = get(values, columns, "value");
            String unit = get(values, columns, "unit");
            String status = get(values, columns, "data_status");
            String sourceId = get(values, columns, "source_id");
            String classification =
                    get(values, columns, "data_classification");
            String methodology =
                    get(values, columns, "methodology_id");

            if (region.isBlank() || pollutant.isBlank()) {
                throw new IOException(
                        "Blank region or pollutant at CSV line "
                                + (lineNumber + 1));
            }

            if (!POLLUTANTS.contains(pollutant)) {
                throw new IOException(
                        "Unsupported pollutant '" + pollutant
                                + "' at CSV line " + (lineNumber + 1));
            }

            if (!"g/kWh".equals(unit)) {
                throw new IOException(
                        "Expected unit g/kWh at CSV line "
                                + (lineNumber + 1) + ", found: " + unit);
            }

            double value;

            try {
                value = Double.parseDouble(valueText);
            } catch (NumberFormatException ex) {
                throw new IOException(
                        "Invalid numeric value at CSV line "
                                + (lineNumber + 1) + ": " + valueText,
                        ex);
            }

            if (!Double.isFinite(value) || value <= 0) {
                throw new IOException(
                        "Value must be a finite positive number at CSV line "
                                + (lineNumber + 1));
            }

            if ("SOURCED".equals(classification)) {
                if (sourceId.isBlank()) {
                    throw new IOException(
                            "SOURCED row has no source_id at CSV line "
                                    + (lineNumber + 1));
                }
            } else if ("SYNTHETIC".equals(classification)) {
                if (!"SYNTHETIC".equals(status)) {
                    throw new IOException(
                            "Synthetic row must have data_status=SYNTHETIC "
                                    + "at CSV line " + (lineNumber + 1));
                }

                if (!sourceId.isBlank()) {
                    throw new IOException(
                            "Synthetic row must not have a source_id "
                                    + "at CSV line " + (lineNumber + 1));
                }

                if (!"JAVA_SYNTHETIC_BASELINE_V1".equals(methodology)) {
                    throw new IOException(
                            "Unexpected synthetic methodology at CSV line "
                                    + (lineNumber + 1));
                }
            } else {
                throw new IOException(
                        "Classification must be SOURCED or SYNTHETIC "
                                + "at CSV line " + (lineNumber + 1));
            }

            Map<String, Double> regionFactors =
                    factors.computeIfAbsent(
                            region, key -> new LinkedHashMap<>());

            Map<String, String> regionClasses =
                    classifications.computeIfAbsent(
                            region, key -> new LinkedHashMap<>());

            if (regionFactors.containsKey(pollutant)) {
                throw new IOException(
                        "Duplicate region/pollutant combination: "
                                + region + " / " + pollutant);
            }

            regionFactors.put(pollutant, value);
            regionClasses.put(pollutant, classification);
        }

        if (factors.isEmpty()) {
            throw new IOException("No usable records found in hybrid CSV.");
        }

        validateCompleteness();
    }

    private void validateCompleteness() throws IOException {
        for (String region : factors.keySet()) {
            Map<String, Double> regionFactors = factors.get(region);

            for (String pollutant : POLLUTANTS) {
                if (!regionFactors.containsKey(pollutant)) {
                    throw new IOException(
                            "Missing " + pollutant
                                    + " value for region " + region);
                }
            }
        }
    }

    private static String get(
            List<String> values,
            Map<String, Integer> columns,
            String columnName) throws IOException {

        int index = columns.get(columnName);

        if (index >= values.size()) {
            throw new IOException(
                    "Missing value for CSV column: " + columnName);
        }

        return values.get(index).trim();
    }

    /**
     * Parses a CSV line while respecting quoted commas and escaped quotes.
     */
    private static List<String> parseCsvLine(String line)
            throws IOException {

        List<String> result = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);

            if (current == '"') {
                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    field.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (current == ',' && !insideQuotes) {
                result.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }

        if (insideQuotes) {
            throw new IOException("Invalid CSV: unclosed quoted field.");
        }

        result.add(field.toString());
        return result;
    }

    @Override
    public Emissions factor(String regionId, int slot) {
        Map<String, Double> values = factors.get(regionId);

        if (values == null) {
            throw new IllegalArgumentException(
                    "Unknown region in hybrid dataset: " + regionId);
        }

        return new Emissions(
                values.get("CO2"),
                values.get("SO2"),
                values.get("NOX"),
                values.get("PM2.5")
        );
    }

    @Override
    public String dataClass(String regionId) {
        if (!factors.containsKey(regionId)) {
            throw new IllegalArgumentException(
                    "Unknown region in hybrid dataset: " + regionId);
        }

        return "HYBRID";
    }

    /**
     * Returns the classification for an individual pollutant.
     */
    public String pollutantDataClass(
            String regionId, String pollutant) {

        Map<String, String> regionClasses =
                classifications.get(regionId);

        if (regionClasses == null
                || !regionClasses.containsKey(pollutant)) {
            throw new IllegalArgumentException(
                    "Unknown region/pollutant: "
                            + regionId + " / " + pollutant);
        }

        return regionClasses.get(pollutant);
    }

    @Override
    public Set<String> activePollutants() {
        return Collections.unmodifiableSet(activePollutants);
    }

    public Set<String> regions() {
        return Collections.unmodifiableSet(factors.keySet());
    }
}
