# Experiment Protocol

**Status: draft.** Freeze before running final experiments. Existing `results/` use SYNTHETIC data and are not findings.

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
Report mean, SD, 95% CI and paired differences with effect sizes. Correct for multiple comparisons (for example Holm). Check test assumptions; consider Wilcoxon signed-rank.

## Fairness checks
- MultiImpact also weighs cost and delay, CarbonOnly does not. Use `Multi[CO2]` versus `Multi[All4]` to isolate the pollutant effect.
- Compare totals only on matched sets of scheduled jobs.
- Report the effect of min-max normalization, which can magnify very small differences.

## Open review items
- Output traffic does not reserve link bandwidth.
- Transfer emissions use factors at job arrival only.
- `results/` predates the network changes; use `results_modeled/` (still preliminary).
