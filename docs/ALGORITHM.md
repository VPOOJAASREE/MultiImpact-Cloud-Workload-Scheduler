# Algorithm and design decisions

## Time and candidates
Time is in hourly slots (slot 0 = 00:00 UTC of day 0; horizon 168). For each job and each region the generator lists (action, region, start):

- **RUN**: home region, start = arrival.
- **WAIT**: home region, any later start up to the latest feasible start.
- **TRANSFER**: any other region; earliest start = arrival + ceil(input transfer time); any later start up to the latest.

Latest start = min(deadline − duration, horizon − duration). Input transfer time = inputGB × 8000 / bandwidthMbps / 3600 hours.

## Feasibility (a candidate is rejected with a recorded reason if)
`REGION_NOT_ALLOWED`, `SECURITY_CLEARANCE` (region clearance < job level), `NO_NETWORK_PATH`, `LATENCY_LIMIT` (transfers only),
`COST_LIMIT`, `DEADLINE`, `CAPACITY` (vCPU or memory over the region's committed timeline).
If nothing is feasible the job is `NO_FEASIBLE_SCHEDULE`.

## Energy, emissions, cost (identical for every strategy)
- hourly kWh = (vcpu × (idle + util × (max − idle)) + memGB × wPerGB) / 1000 × PUE
- execution emissions = sum over execution hours of hourly kWh × factor(region, hour), per pollutant
- transfer kWh = (input + output GB) × kWh/GB; transfer emissions = transfer kWh × average(factor(home, arrival), factor(dest, arrival)), counted once
- cost = vcpu × hours × price(dest), plus input × egress(home) + output × egress(dest) when transferred

Decision-time factors may differ from accounting-time factors (uncertainty experiments): strategies decide with
`NoisyEnvData`, while emissions are always accounted with the true data.

## Score (MultiImpact)
Score = w1·N_CO2 + w2·N_SO2 + w3·N_NOx + w4·N_PM2.5 + w5·N_Cost + w6·N_Delay + w7·N_Transfer
Default weights 0.15, 0.15, 0.15, 0.15, 0.15, 0.15, 0.10 (sum 1). N_Transfer is non-emission overhead (GB moved);
transfer emissions are inside the pollutant terms. Lowest score wins; ties: earlier completion, lower cost, region id.

## Baselines
- **Conventional**: earliest feasible start, preferring RUN > WAIT > TRANSFER, then cheapest.
- **CarbonOnly**: minimum CO2 (ties: earlier completion, cheaper).

## Decisions made while testing (kept for transparency)
1. **Transfer energy default 0.06 → 0.01 kWh/GB.** At 0.06, moving a typical dataset used several times the energy of the job itself and TRANSFER was almost never useful. The literature range is wide, so this is a CLI option and the `transfer_energy_*` experiment reports 0.001, 0.01 and 0.06.
2. **Normalization mean → min–max (default).** The first draft divided each term by its mean over feasible candidates. A few huge-data TRANSFER candidates inflated the means, flattening differences among home-region options so the Delay term dominated and MultiImpact never waited. Min–max puts every term on 0..1. Both remain available and are compared in the `normalization` scenario. Treat this as a tunable modelling choice and report it.
3. **Delay** uses the same normalization as every other term (an earlier bounded-slack variant was on a different scale).

## Known limitations
- Single instance model per job (no instance families, no GPUs); no preemption or migration mid-run.
- Jobs are scheduled online in arrival order (priority breaks ties); no global optimization.
- Capacity is a simple per-region vCPU/memory budget.
- Transfer emission attribution (average of two grids at arrival time) is a documented simplification.

## Network update (supersedes the transfer-time rules above)
- Input transfers share each inter-region link first come, first served, in scheduling order. Home and destination pair define the link.
- A TRANSFER can start only after its input finishes (rounded up to the next slot).
- Output return time (rounded up) is added to completion and must meet the deadline. Output traffic does not yet reserve link capacity.
- The environmental CSV loader rejects negative, non-numeric, duplicate and missing-slot rows.
