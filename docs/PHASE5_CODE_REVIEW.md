# Phase 5 Code Review

## Scope
Reviewed the supplied Phase 4 Java source, tests, data loader, scoring, simulator, experiment runner and saved CSV outputs. The review is limited to the files in the uploaded archive; it is not a formal security audit or independent validation of source datasets.

## Changes made in Phase 5

1. **Normalization comparison fairness:** the normalization experiment now uses the same active-pollutant-aware `Weights` object for both MINMAX and MEAN. Previously it used `Weights.defaults()` (four pollutant dimensions) even though the active master dataset only supports CO₂. That changed the objective weights at the same time as normalization, confounding the comparison.
2. **Paired-test numerical stability:** `Stats.paired` now calculates the two-sided Student-t tail directly using the regularized incomplete beta function instead of subtracting a CDF value from 1. This avoids catastrophic cancellation for very large absolute t statistics.
3. **Regression test:** added an extreme-statistic test that verifies a very small nonzero p-value remains representable.
4. **Holm output:** generated a separate `paired_tests_holm.csv`, applying Holm correction within each scenario and strategy-pair family.

## Verification
- Java 21 compilation succeeded.
- Automated tests: 39 passed, 0 failed.
- Experiment rerun: 200 jobs × 30 seeds.
- All 16 experiment scenarios completed.

## Verified behavior
- Feasibility constraints are checked before selection.
- Empty feasible sets return `NO_FEASIBLE_SCHEDULE`.
- Capacity reservations are committed for chosen execution.
- Input transfer time and input-link reservation are modeled.
- Emissions are accounted using `trueEnv`; decisions use `decisionEnv`.
- Transfer emissions are included once in total pollutant emissions.
- Missing pollutant factors are excluded from active dimensions and represented as `NA` in result CSVs.
- Seeded workload generation and repeat simulation are deterministic under the current model.

## Remaining engineering/model limitations
- Output-return traffic adds time to completion but does not reserve shared link capacity.
- Transfer emissions use an arrival-time average of home and destination factors.
- No real cloud execution adapter, CloudSim Plus integration, provider pricing API, measured network data, or datacenter telemetry is included.
- Environmental input is annual/static and incomplete for three pollutants.
- The project should not claim operational cloud deployment or real-world emissions reductions.

## Recommended next research extensions
1. Complete region-comparable SO₂, NOₓ and PM₂.₅ factors with aligned boundaries and vintages.
2. Replace placeholder cost, PUE and network values with documented measurements or provider data.
3. Model output traffic contention and transfer direction explicitly.
4. Add non-parametric paired sensitivity tests and predefine primary endpoints.
5. Validate against an external simulator or a controlled cloud testbed.
