# Multi-Impact Environmental Workload Scheduler

A Java 21 project that schedules cloud jobs across geo-distributed regions (RUN / WAIT / TRANSFER) while
considering **CO₂, SO₂, NOₓ and PM₂.₅**, deadlines, capacity, cost, network and security rules. It compares three
schedulers on identical workloads: **Conventional**, **CarbonOnly** and the proposed **MultiImpact**.

## READ THIS FIRST: what is real and what is placeholder

| Item | Status |
|---|---|
| Scheduling algorithm, feasibility rules, emission accounting, simulator, statistics, dashboard | Implemented and tested (39 automated checks in Phase 5 validation) |
| Environmental emission factors | Phase 2 master table loaded by default. Current globally complete coverage is CO2 only; missing pollutants are disabled and reported as NA/null. |
| `data/regions.csv` prices, PUE, egress fees | **ILLUSTRATIVE** placeholders. Replace with AWS Price List API values. |
| `data/network.csv` bandwidth / latency | **ASSUMPTION** values. Replace with measurements. |
| Power model (1–4 W/vCPU, 0.4 W/GB, 0.01 kWh/GB transfer) | Documented assumptions in `EnergyModel`; transfer energy is a CLI option |

**Consequence:** the numbers in `results/` demonstrate that the machinery works. They are **not research findings**.
The synthetic data was written by hand, so a result such as "MultiImpact reduces SO₂" on it is partly circular.
For a paper you must load real or properly modeled factors (see "Using real data").

## What is NOT in this zip (and why)

The Phase 3 integration uses the Phase 2 long-format master table by default. Annual factors are repeated across simulated hourly slots; they are not hourly forecasts. The current globally complete pollutant coverage is CO2 only. To avoid giving you untested code, this version contains **no CloudSim Plus, no Spring
Boot, no PostgreSQL and no React**. Instead:

- The simulator is a self-contained discrete-time simulator (`com.ecosched.sim`) with zero dependencies.
- The dashboard is a plain HTML page served by the JDK's built-in HTTP server.
- Results are written to CSV instead of PostgreSQL.

The scheduler (`com.ecosched.core`) does not depend on the simulator, so these can be added later without
rewriting it (see "Next steps").

## Requirements

- JDK 21 and VS Code with the **Extension Pack for Java** (it will offer to import the Maven project).
- Maven is optional. Everything also compiles with plain `javac`.

## Run it in VS Code

1. Unzip, then `File > Open Folder` on `eco-scheduler`.
2. Open **Run and Debug** (Ctrl+Shift+D) and pick a configuration:
   - **Run tests**: 39 checks, all should PASS.
   - **Demo**: 5 jobs through all three schedulers, with a written explanation per decision.
   - **Serve dashboard**: then open <http://localhost:8080>.
   - **Run experiments**: writes `results/*.csv` (a few seconds).

### Command line

```bash
# with Maven (not tested by the author; it is a minimal pom with no dependencies)
mvn package
java -jar target/eco-scheduler-1.0.0.jar serve --port 8080

# with plain javac (this is how the project was tested)
mkdir out
javac -d out $(find src -name "*.java")          # PowerShell: javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out:src/main/resources com.ecosched.Main serve      # Windows: use ; instead of :
java -cp out com.ecosched.Main experiments --jobs 200 --seeds 30 --out results
java -cp out com.ecosched.AllTests
```

Options for every command: `--data data` and `--transfer-kwh-per-gb 0.01`.
Always run from the project root, because `data/` is read relative to it.

## Project layout

```
data/                  regions.csv, network.csv  (editable; optional env_factors.csv for real data)
src/main/java/com/ecosched/
  model/               Job, Region, Network, Emissions, Action
  env/                 EnvData interface; SyntheticEnvData, CsvEnvData, NoisyEnvData
  energy/              EnergyModel (power and transfer-energy assumptions)
  core/                CandidateGenerator, EmissionModel, CapacityTimeline, Scorer, Weights,
                       Strategy (Conventional, CarbonOnly, MultiImpact), Explainer
  sim/                 WorkloadGenerator, Simulator, ExperimentRunner, Stats
  web/                 DashboardServer, Json
src/main/resources/web/index.html     the dashboard
src/test/java/.../AllTests.java       tests
docs/ALGORITHM.md      equations and design decisions
results/               CSVs produced by the experiments (from SYNTHETIC data)
```

## Dashboard pages

- **Regions**: region metadata and average emission factors, with the data class shown as a badge.
- **Submit job**: fill in a job; see the decision of all three schedulers, the explanation, the best-scoring candidates and the rejected options with reasons.
- **Compare strategies**: runs a seeded workload through all three schedulers; shows means and paired p-values.

## Experiments (`results/`)

`runs.csv` (every run), `summary.csv` (mean, SD, 95% CI), `paired_tests.csv` (paired t-tests against CarbonOnly and
Conventional). Scenarios: baseline, deadline_tight/relaxed, bandwidth_low/high, data_small/large,
uncertainty_sigma_*, transfer_energy_*, ablation (CO₂ only, +SO₂, +NOₓ, all four), normalization (min-max vs mean),
weight_sensitivity. The same seeds always give identical results.

**Reading the results carefully**
- Totals are only comparable when `scheduled_jobs` is similar (some jobs can be infeasible under one strategy).
- Part of any MultiImpact vs CarbonOnly difference comes from the Delay term (CarbonOnly waits until the deadline). To isolate the effect of the extra pollutants, compare `Multi[CO2]` with `Multi[All4]` in the `ablation` scenario.
- `deadline_met_ratio` is the share of *submitted* jobs completed by deadline; scheduled jobs always meet their deadline by construction.

## Phase 3 master data integration

The project now reads `data/processed/environmental_factors.csv` automatically. Missing pollutant factors are never treated as zero: only pollutants complete across all configured regions are activated. At present this is CO2 only. See `docs/PHASE3_INTEGRATION.md`.

The older hourly adapter remains available as a fallback. Its expected file format is `data/env_factors.csv` (picked up automatically if it covers all regions):

```
region,slot,co2,so2,nox,pm25,data_class
us-east-1,0,381.2,0.31,0.26,0.031,SOURCED
us-east-1,1,379.8,0.30,0.25,0.030,SOURCED
...
```

Grams per kWh; one row per hourly slot (it repeats cyclically). Use `SOURCED` for values published directly by an
official dataset and `MODELED` for values you compute (e.g. generation mix × per-fuel emission factors). Never mix
ambient air-quality concentrations (AQI) with emission factors. Document every source in your report.

## Next steps (suggested order)

1. Load real/modeled factors and real prices; re-run the experiments; report data classes in the paper.
2. Add a Spring Boot layer around `core` + `sim` (the REST handlers in `DashboardServer` show the calls needed).
3. Add PostgreSQL persistence for decisions and experiment runs.
4. Add a CloudSim Plus adapter: one `Datacenter` per region, one `Cloudlet` per job, with `core` choosing the datacenter and delay.
5. Optional: a React front end over the same JSON API; limited real-cloud validation.
\n\n## Phase 3 status\n\nSee [`docs/PHASE3_INTEGRATION.md`](docs/PHASE3_INTEGRATION.md) for implementation details, limitations, test instructions and interpretation rules.\n

## Phase 5 validation package

Phase 5 includes a final code review and reproducible rerun of the experiment matrix:
- `docs/PHASE5_FINAL_REPORT.md` — research results, sensitivity interpretation, statistical method and limitations.
- `docs/PHASE5_CODE_REVIEW.md` — reviewed behavior, fixes and remaining engineering limitations.
- `results_phase5/runs.csv` — per-seed experiment records (`NA` for unavailable pollutant totals).
- `results_phase5/summary.csv` — means, SDs and 95% CI half-widths.
- `results_phase5/paired_tests.csv` — paired comparisons.
- `results_phase5/paired_tests_holm.csv` — Holm-adjusted p-values within each scenario/strategy-pair family.
- `results_phase5/scenario_strategy_means.csv` — compact scenario-by-strategy summary.
- `results_phase5/baseline_*.png` — baseline metric charts.

Phase 5 corrected the normalization comparison to hold active-pollutant weights constant and improved the numerical stability of paired-test p-values. The final validation run reports 39 passed, 0 failed.

**Scientific scope warning:** the current region-complete environmental data enables CO₂ only. SO₂, NOₓ and PM₂.₅ remain unavailable (`NA`). Current findings are simulation results under documented assumptions, not measured cloud-provider emissions reductions.
