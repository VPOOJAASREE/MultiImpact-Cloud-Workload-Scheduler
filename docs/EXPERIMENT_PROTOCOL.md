# Experiment Protocol

**Status: Phase 5 rerun completed; interpret with the limitations below.** `results_phase5/` uses the Phase 2 master environmental dataset. Its globally complete pollutant coverage is CO₂ only.

## Strategies
Conventional, CarbonOnly, MultiImpact (see `ALGORITHM.md`).

## Metrics
CO2, SO2, NOx, PM2.5, cost, transfer GB and kWh, scheduled jobs, deadline-met ratio, completion time, utilization, scheduling time, RUN/WAIT/TRANSFER counts.

## Existing defaults
200 jobs, 30 seeds, 48 h arrival span, 168 h horizon, identical workloads per seed.

## Planned experiments
| Experiment | In current code |
|---|---|
| Strategy comparison | Yes |
| Pollutant ablation | Yes |
| Environmental weight sensitivity | Partly (total share only, not per pollutant) |
| Deadlines and data size | Yes |
| Other workload types and arrival patterns | No |
| Forecast uncertainty | Yes (independent log-normal noise) |
| Bandwidth scaling | Yes |
| Shared-link congestion | Input transfers only |
| Scalability | No |

## Statistics
Report mean, SD, 95% CI and paired differences with effect sizes. `results_phase5/paired_tests_holm.csv` applies Holm correction within each scenario and strategy-comparison family. Check test assumptions; consider Wilcoxon signed-rank. The correction is not global across every scenario in the entire study.

## Fairness checks
- MultiImpact also weighs cost and delay, CarbonOnly does not. Use `Multi[CO2]` versus `Multi[All4]` to isolate the pollutant effect.
- Compare totals only on matched sets of scheduled jobs.
- Report the effect of min-max normalization, which can magnify very small differences.

## Open review items
- Output traffic does not reserve link bandwidth.
- Transfer emissions use factors at job arrival only.
- `results/` predates the network changes; use `results_modeled/` (still preliminary).


## Phase 5 execution record
- Jobs: 200 per workload; seeds: 30.
- Scenarios: 16.
- Java tests: 39 passed, 0 failed.
- The normalization comparison now holds active-pollutant weights constant across MINMAX and MEAN.
- Paired t-test tail probability is evaluated directly to avoid CDF subtraction cancellation.
- See `PHASE5_FINAL_REPORT.md` and `PHASE5_CODE_REVIEW.md`.
