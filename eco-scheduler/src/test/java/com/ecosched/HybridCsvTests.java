
package com.ecosched;

import com.ecosched.env.HybridCsvEnvData;
import com.ecosched.model.Emissions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

public final class HybridCsvTests {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static void rejects(String name, String csv) throws Exception {
        Path file = Files.createTempFile("hybrid-test", ".csv");

        try {
            Files.writeString(file, csv);

            boolean rejected = false;

            try {
                new HybridCsvEnvData(file);
            } catch (IOException e) {
                rejected = true;
            }

            check(name, rejected);

        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static String header =
        "region_id,pollutant,value,unit,data_status,source_id,"
        + "data_classification,methodology_id\n";

    private static String validRows =
        "region-a,CO2,400,g/kWh,FINAL,source-1,SOURCED,OFFICIAL\n"
        + "region-a,SO2,2,g/kWh,SYNTHETIC,,SYNTHETIC,"
        + "JAVA_SYNTHETIC_BASELINE_V1\n"
        + "region-a,NOX,3,g/kWh,SYNTHETIC,,SYNTHETIC,"
        + "JAVA_SYNTHETIC_BASELINE_V1\n"
        + "region-a,PM2.5,0.5,g/kWh,SYNTHETIC,,SYNTHETIC,"
        + "JAVA_SYNTHETIC_BASELINE_V1\n";

    public static void main(String[] args) throws Exception {

        Path validFile = Files.createTempFile("hybrid-valid", ".csv");

        try {
            Files.writeString(validFile, header + validRows);

            HybridCsvEnvData data = new HybridCsvEnvData(validFile);

            check("valid hybrid CSV loads", data.regions().contains("region-a"));

            check("all four pollutants are active",
                data.activePollutants().equals(
                    Set.of("CO2", "SO2", "NOX", "PM2.5")));

            Emissions emissions = data.factor("region-a", 0);

            check("CO2 factor loads correctly",
                Math.abs(emissions.co2() - 400.0) < 1e-9);

            check("SO2 factor loads correctly",
                Math.abs(emissions.so2() - 2.0) < 1e-9);

            check("NOX factor loads correctly",
                Math.abs(emissions.nox() - 3.0) < 1e-9);

            check("PM2.5 factor loads correctly",
                Math.abs(emissions.pm25() - 0.5) < 1e-9);

            check("sourced classification is retained",
                data.pollutantDataClass("region-a", "CO2")
                    .equals("SOURCED"));

            check("synthetic classification is retained",
                data.pollutantDataClass("region-a", "SO2")
                    .equals("SYNTHETIC"));

        } finally {
            Files.deleteIfExists(validFile);
        }

        rejects("missing required column rejected",
            "region_id,pollutant,value,unit\n");

        rejects("invalid unit rejected",
            header + validRows.replace("g/kWh", "kg/MWh"));

        rejects("zero factor rejected",
            header + validRows.replace("400", "0"));

        rejects("negative factor rejected",
            header + validRows.replace("400", "-400"));

        rejects("duplicate region pollutant rejected",
            header + validRows
                + "region-a,CO2,500,g/kWh,FINAL,source-2,SOURCED,OFFICIAL\n");

        rejects("missing pollutant rejected",
            header + validRows.replace(
                "region-a,PM2.5,0.5,g/kWh,SYNTHETIC,,SYNTHETIC,"
                + "JAVA_SYNTHETIC_BASELINE_V1\n", ""));

        rejects("sourced row without source ID rejected",
            header + validRows.replace("source-1", ""));

        rejects("synthetic row with source ID rejected",
            header + validRows.replace(
                "SYNTHETIC,,SYNTHETIC",
                "SYNTHETIC,source-2,SYNTHETIC"));

        rejects("incorrect synthetic methodology rejected",
            header + validRows.replace(
                "JAVA_SYNTHETIC_BASELINE_V1",
                "UNKNOWN_METHOD"));

        System.out.printf(
            "%nHybrid tests: %d passed, %d failed%n",
            passed, failed);

        if (failed > 0) {
            System.exit(1);
        }
    }
}
