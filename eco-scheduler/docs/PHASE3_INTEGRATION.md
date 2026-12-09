# Phase 3 — Environmental data integration into the Java scheduler

## Objective
Connect the audited Phase 2 master table to the existing Java 21 scheduling engine without silently converting missing pollutant factors into zero emissions.

## Implemented
1. `MasterCsvEnvData` reads `data/processed/environmental_factors.csv` (long format).
2. The loader validates required columns, `g/kWh` units, finite non-negative values, duplicate region/pollutant pairs, and coverage for every configured region.
3. A pollutant is enabled for scheduling only when it has a populated factor for **every configured region**. Current common coverage is CO2 only.
4. Annual/static factors are repeated across simulation time slots. This is a constant-factor approximation, not an hourly forecast.
5. `World` prefers the Phase 2 master table. It only uses the older hourly `env_factors.csv` if the master table is absent; otherwise synthetic data is a final fallback.
6. The default MultiImpact strategy uses only globally complete pollutant dimensions. The environmental score share is preserved and divided among active pollutants.
7. Experiment pollutant ablation is restricted to active pollutants. Unsupported pollutant metrics are written as `NA` in experiment CSVs and as JSON `null` in dashboard responses.
8. Dashboard region metadata exposes `activePollutants` and a data-class label.
9. Tests verify master data selection, Singapore's EMA factor, active pollutant coverage and weight configuration.

## Current data integration state
- Five configured regions are loaded from `data/regions.csv`.
- 20 pollutant slots are read from the Phase 2 master dataset.
- 9 numeric factors exist in the master dataset; 11 are missing.
- CO2 is the only pollutant with complete coverage across all five regions.
- The Singapore 2024 CO2 factor loads as 400.907 g/kWh.
- SO2, NOX and PM2.5 are not treated as zero. They are disabled globally for the current scheduler run.

## Critical interpretation
The current real-data run is a **CO2 + cost + delay + transfer-volume scheduling experiment**, not a four-pollutant optimization experiment. The India coal-only factors are deliberately not loaded into the national-grid master table. Germany and US partial pollutant values are retained for future research, but cannot be used in a fair all-region comparison until compatible factors exist for all regions.

The source factors are annual or multi-year static values. They are repeated at each hourly slot for simulation convenience. The model therefore cannot claim to react to hourly grid-carbon changes. For time-aware environmental scheduling, obtain hourly or sub-hourly regional data and preserve its timestamp and boundary.

## Build and test
From the project root:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.ecosched.AllTests
```

Expected result: all automated checks pass. The exact test count may increase as further checks are added.

## Run a real-data demonstration

```powershell
java -cp out com.ecosched.Main demo --data data
```

The startup log should state:
`Environmental source: Phase 2 master CSV; active pollutants: [CO2]`

It should also warn that other pollutant totals are unavailable and must not be interpreted as zero.

## Run experiments

```powershell
java -cp out com.ecosched.Main experiments --jobs 200 --seeds 30 --data data --out results_phase3
```

In `runs.csv`, `summary.csv`, and `paired_tests.csv`, unavailable pollutant columns are marked `NA`. Do not replace these with zeros during analysis. Compare only supported metrics. Current pollutant ablation contains only the globally supported CO2 dimension.

## Phase 3 completion criteria
Phase 3 implementation is complete when:
- [x] Phase 2 master CSV is the default environmental source.
- [x] Data validation and provenance-aware loading are active.
- [x] Missing pollutant dimensions are excluded rather than treated as zero.
- [x] MultiImpact weights adapt to the active pollutant set.
- [x] Experiment outputs mark unavailable pollutant metrics as NA.
- [x] Dashboard API marks unavailable pollutant values as null and exposes active coverage.
- [x] Automated integration tests pass.

Phase 3 software integration is complete. Scientific completeness remains limited by Phase 2 source coverage; completing the missing SO2/NOX/PM2.5 factors is a separate data-research task.
