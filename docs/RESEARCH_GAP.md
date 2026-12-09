# Research Gap

**Status: working hypothesis, NOT established.** Confirm or revise after the literature review (steps 13–16).

## Candidate gap
Carbon-aware geo-distributed scheduling may give limited attention to air pollutants (SO2, NOx, PM2.5) jointly with CO2, under deadline, capacity, cost, network and security constraints. Do not claim novelty until the review supports it.

## Draft research questions
1. How do schedules chosen with four pollutants differ from schedules chosen with CO2 only?
2. What trade-offs in CO2, cost, delay and data transfer accompany any pollutant reduction?
3. How sensitive are the results to weights, transfer energy, data uncertainty and workload?

## Draft contributions (to verify)
- A multi-impact RUN / WAIT / TRANSFER scheduling method
- A documented multi-region emission-factor dataset with data-quality labels
- A reproducible comparison with ablation and sensitivity analysis

## Evidence needed to claim the gap
- [ ] At least 20 papers compared
- [ ] Closest competing approaches identified, including multi-pollutant, water and health-aware scheduling
- [ ] A specific difference from each close competitor stated

## Competing work found
Han, Wu, Li, Wierman and Ren, "Health-Informed Computing", arXiv:2412.06288, already uses air-pollutant and health impacts in data-center load management. Do not claim to be the first pollutant-aware scheduler. Candidate difference (verify): job-level deadlines, capacity, security rules and link contention.
