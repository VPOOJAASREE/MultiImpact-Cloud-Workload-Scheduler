# Eco-Scheduler — Phase 5 Validation and Results Report

**Project:** A Constraint-Aware Multi-Pollutant Optimization Framework for Adaptive Workload Scheduling in Geo-Distributed Cloud Environments  
**Phase:** 5 — validation, reproducibility, statistical review and research documentation  
**Dataset class:** `PHASE2_MASTER_STATIC_CO2`  
**Experiment configuration:** 200 generated jobs per workload × 30 paired seeds  
**Execution date in supplied project context:** 8 December 2026

## 1. Executive summary

Phase 5 completed a source-level review, corrected two experiment/statistics issues, reran the automated test suite and reran the complete experiment matrix. The final validation build reports **39 passed, 0 failed**. The regenerated Phase 5 outputs contain 1,590 run records, 848 strategy/metric summary rows and 672 paired-test rows across 16 scenarios.

The environmental dataset currently enables **CO₂ only** because CO₂ is the only pollutant with complete factor coverage across all five configured region proxies. SO₂, NOₓ and PM₂.₅ are recorded as unavailable (`NA`); they are not zero and are not included in the evaluated optimization objective. Therefore, the current experiment is a CO₂-aware, cost/delay/transfer multi-objective scheduling evaluation, not an empirical validation of four-pollutant optimization.

## 2. Phase 5 changes

### 2.1 Normalization experiment corrected

The previous normalization experiment instantiated both `Multi[minmax]` and `Multi[mean]` with the four-pollutant default weights. With only CO₂ active, that left only 0.15 weight on the available environmental dimension while the main `MultiImpact` policy assigns 0.60 to CO₂. That made the normalization comparison change both the normalization method and the effective objective weights.

The experiment now reuses the active-pollutant-aware weights from `World.multiImpactStrategy()` for both normalization variants. The normalization scenario therefore varies the normalization method while keeping the weights constant.

### 2.2 Paired-test tail probability improved

The paired t-test previously computed its two-sided p-value as `2 * (1 - CDF)`, which can lose precision for very large t statistics due to floating-point cancellation. It now evaluates the two-sided Student-t tail directly using the regularized incomplete beta function. A regression test checks that an extreme t statistic retains a nonzero tail probability.

### 2.3 Multiple-comparison output added

`results_phase5/paired_tests_holm.csv` adds Holm-adjusted p-values within each scenario and strategy-comparison family. The original `paired_tests.csv` is preserved unchanged. Adjusted values should be used when interpreting the multiple metrics tested within a scenario/comparison family. These adjustments do not correct across every scenario in the full study.

## 3. Baseline results

Values are means across 30 paired seeds. All strategies schedule an average of 198.37 of 200 jobs, with 1.63 infeasible jobs and a 99.18% deadline-met ratio.

| Metric | Conventional | CarbonOnly | MultiImpact |
|---|---:|---:|---:|
| CO₂ (g) | 21,942.41 | 20,484.08 | 20,562.17 |
| Cost (USD) | 494.04 | 509.66 | 508.01 |
| Mean completion (h) | 3.660 | 3.829 | 3.785 |
| Data transferred (GB) | 549.71 | 738.06 | 678.27 |
| Transfer energy (kWh) | 5.497 | 7.381 | 6.783 |
| Deadline-met ratio | 99.18% | 99.18% | 99.18% |
| Scheduled jobs | 198.37 | 198.37 | 198.37 |
| Infeasible jobs | 1.63 | 1.63 | 1.63 |

### 3.1 Baseline interpretation

- Compared with Conventional, MultiImpact's modeled CO₂ total is 6.29% lower, while cost is 2.83% higher, mean completion time is 3.42% higher, and transfer energy is 23.39% higher.
- Compared with CarbonOnly, MultiImpact's modeled CO₂ total is 0.38% higher, cost is 0.32% lower, mean completion time is 1.14% lower, and transfer energy is 8.10% lower.
- Deadline success and scheduled-job counts are the same at the reported mean precision.

The paired tests show these differences are statistically detectable for several metrics. For example, MultiImpact versus Conventional CO₂ has an unadjusted p-value of approximately 5.82e-15 and a Holm-adjusted p-value of approximately 5.82e-14 within that scenario/comparison family. Statistical significance does not imply practical superiority across all objectives.

## 4. Sensitivity and ablation results

The 16 scenarios in the regenerated output are:

1. `baseline`
2. `deadline_tight`
3. `deadline_relaxed`
4. `bandwidth_low_0.1x`
5. `bandwidth_high_4x`
6. `data_small_0.1x`
7. `data_large_5x`
8. `uncertainty_sigma_0.1`
9. `uncertainty_sigma_0.25`
10. `uncertainty_sigma_0.5`
11. `transfer_energy_0.001_kwh_per_gb`
12. `transfer_energy_0.01_kwh_per_gb`
13. `transfer_energy_0.06_kwh_per_gb`
14. `ablation`
15. `normalization`
16. `weight_sensitivity`

The full means by scenario and strategy are in `results_phase5/scenario_strategy_means.csv`. The raw runs, summary statistics and paired tests are retained in the same folder.

### 4.1 Environmental weight sensitivity

Increasing the environmental share from 0.2 to 0.9 moves the MultiImpact CO₂ mean from approximately 21,723 g to 20,488 g. At the same time, cost increases from approximately $492.14 to $509.22 and transfer energy increases from approximately 5.334 kWh to 7.225 kWh. This illustrates the modeled trade-off between environmental priority and operational overhead. These are sensitivity results under the current single active CO₂ factor, not multi-pollutant findings.

### 4.2 Normalization sensitivity

With active-pollutant-aware weights held constant:
- `Multi[minmax]`: mean CO₂ 20,562.17 g; cost $508.01; completion 3.785 h.
- `Multi[mean]`: mean CO₂ 21,040.51 g; cost $498.93; completion 3.706 h.

Thus the selected normalization method materially changes candidate rankings and outcomes. Min-max favors lower modeled CO₂ in this experiment, while mean normalization yields lower cost and completion time. Neither is universally superior; the choice should be justified and sensitivity reported.

### 4.3 Pollutant ablation

Ablation is restricted to `CO2` because only CO₂ is globally complete. The project correctly does not create SO₂-only, NOₓ-only, PM₂.₅-only or all-four ablation runs from incomplete data. A valid multi-pollutant ablation requires comparable, sufficiently complete factors for the configured regions and consistent boundaries.

## 5. Statistical method and interpretation

- Each strategy is evaluated on the same generated workload for each seed.
- The reported comparison is paired by seed.
- Summary outputs report mean, sample standard deviation and a 95% t-based confidence-interval half-width.
- Paired Student t-tests report paired mean differences and confidence intervals.
- Holm-adjusted p-values are supplied per scenario and strategy-comparison family in `paired_tests_holm.csv`.

The paired t-test assumes the paired differences are reasonably well behaved. The project does not currently provide a Wilcoxon signed-rank sensitivity analysis, a global correction across every scenario, or a pre-registered hypothesis hierarchy. Treat the p-values as model-based evidence, not as a substitute for assumption checks or independent replication.

## 6. Code and model review

### Verified in the supplied implementation and final test run

- Feasibility rejection reasons include region allow-list, security clearance, missing network path, latency, cost, deadline and capacity.
- A job with no feasible candidate is reported as `NO_FEASIBLE_SCHEDULE`.
- The energy calculation and execution-emission aggregation have direct tests.
- Transfer emissions are included once in the accounted pollutant total and the transfer score term separately measures GB moved.
- The simulator uses the decision-time environmental data for choices and the true environmental data for accounting.
- Seeded workload generation and repeated simulation are tested for reproducibility.
- The master CSV loader activates only pollutants with complete coverage across all configured regions.
- Missing pollutant metrics are written as `NA` in summary and paired-test outputs and as `NA` in the raw run output.

### Known limitations retained and documented

- Cloud region IDs are geographic proxies, not measured datacenter electricity mixes.
- Environmental factors are annual/static proxies repeated across simulated hourly slots, not hourly forecasts.
- The current complete coverage is CO₂ only; Japan's CO₂ factor is consumption-side while other national proxies may use different boundaries/vintages; the US subregion mapping is provisional.
- Region prices, PUE and network bandwidth/latency are illustrative assumptions, not live cloud-provider measurements.
- The compute power model and transfer kWh/GB are assumptions.
- Transfer emissions use the average home/destination factor at job arrival as a simplified attribution rule.
- Input transfers reserve shared-link capacity, but output traffic does not yet reserve link capacity.
- The simulator is a custom discrete-time model, not a real AWS deployment or a CloudSim Plus validation.
- The current model does not include full uncertainty calibration, real-time grid signals, actual datacenter security attestations, or live provider pricing.

## 7. Final validation

- Java compiler: OpenJDK 21.
- Full compile: successful.
- Automated test suite: **39 passed, 0 failed**.
- Full experiment rerun: successful.
- Experiment configuration: 200 jobs × 30 seeds.
- Scenario count: 16.
- Output files: `runs.csv`, `summary.csv`, `paired_tests.csv`, `paired_tests_holm.csv`, `scenario_strategy_means.csv`.

## 8. Reproduction commands

Run from the project root in PowerShell:

```powershell
Remove-Item out -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force out | Out-Null
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.ecosched.AllTests
java -cp out com.ecosched.Main experiments --jobs 200 --seeds 30 --data data --out results_phase5
```

To serve the dashboard:

```powershell
New-Item -ItemType Directory -Force out\web | Out-Null
Copy-Item src\main\resources\web\* out\web\ -Recurse -Force
java -cp out com.ecosched.Main serve --port 8080 --data data
```

Open `http://localhost:8080`.

## 9. Research conclusion

The current simulation demonstrates a reproducible trade-off between conventional scheduling, CO₂-only scheduling and an active-factor-aware weighted scheduler under the project's modeled assumptions. In the baseline, MultiImpact lowers modeled CO₂ relative to Conventional but incurs higher cost, completion time and transfer energy; relative to CarbonOnly it modestly reduces cost, completion time and transfer energy while producing slightly higher CO₂.

The current evidence supports a **simulation-method and CO₂-aware scheduling trade-off** claim. It does not yet support a claim that the framework reduces SO₂, NOₓ or PM₂.₅, that it optimizes all four pollutants empirically, or that it reduces real cloud-provider emissions. Those claims require better comparable pollutant data, measured or defensible regional energy/network inputs, and external validation.
