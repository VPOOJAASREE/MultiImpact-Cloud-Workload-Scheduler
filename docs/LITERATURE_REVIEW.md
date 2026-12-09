# Literature Review

**Status: in progress (Stage 3).** Target: at least 20 papers. Papers are added only after checking a DOI or publisher/institutional publication record. The first six papers below have verified publication records; detailed full-text extraction remains pending where noted.

## Search log

| Date | Database / source | Query | Results | Kept |
|---|---|---|---|---|
| 2026-12-09 | IEEE Xplore, ACM, MIT DSpace, MDPI, Wiley, IBM Research | carbon-aware scheduling; geo-distributed workload shifting; spatio-temporal scheduling; renewable-aware cloud scheduling | Search results reviewed; exact result count not recorded | 6 |

Suggested databases: IEEE Xplore, ACM Digital Library, Scopus, Google Scholar.

Suggested queries: "carbon-aware scheduling", "geo-distributed workload shifting", "multi-objective cloud scheduling emissions", "air pollution aware data center", "health-informed computing".

## Inclusion criteria

Peer-reviewed (label preprints), and about scheduling or placement with an environmental objective, or environmental accounting for computing.

## Comparison matrix

| # | Citation + DOI | Algorithm | Objectives | Pollutants | Space / time shifting | Constraints | Dataset | Baselines | Limitations | Verified |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Bahreini, Tantawi and Youssef (2023), A Carbon-aware Workload Dispatcher in Cloud Computing Systems. DOI: 10.1109/CLOUD60044.2023.00032 | Randomized-rounding approximation and sample-based scheduling algorithms | Carbon emissions and resource-aware placement | CO2 / grid carbon intensity | Geographic placement and workload scheduling across distributed data centres | Computational resource availability; optimization problem identified as NP-hard | Real-world data; exact dataset details require full-text review | Approximation algorithm and sample-based improvement | Abstract does not establish multi-pollutant optimization or detailed deadline treatment | DOI and IBM Research publication record checked |
| 2 | Sukprasert et al. (2024), On the Limitations of Carbon-Aware Temporal and Spatial Workload Shifting in the Cloud. DOI: 10.1145/3627703.3650079 | Data-driven analysis of practical and ideal shifting benefits | Carbon-emission reduction and practical scheduling benefit | CO2 / carbon intensity | Both spatial and temporal shifting | Batch and interactive workload characteristics, job duration, deadlines and SLOs | Carbon-intensity data from 123 regions | Simple scheduling policies compared with more sophisticated approaches | Finds practical reduction limits; not a proposed multi-pollutant scheduler | Final ACM publication record at MIT DSpace checked |
| 3 | Asadov et al. (2025), Carbon-Aware Spatio-Temporal Workload Shifting in Edge-Cloud Environments: A Review and Novel Algorithm. DOI: 10.3390/su17146433 | Literature review and proposed spatio-temporal algorithm | Operational and embodied carbon considerations | Carbon footprint; no joint SO2, NOx and PM2.5 objective established | Both spatial and temporal shifting | Workload and carbon-intensity forecasting; edge-cloud placement | Review of 28 studies; proposed algorithm is supported by theoretical arguments | Reviewed approaches in the 28-study literature | Authors state that parts of the proposed algorithm are not fully implemented | MDPI publisher page and DOI checked |
| 4 | Hewage, Ilager, Rodriguez and Buyya (2025), A Framework for Carbon-Aware Real-Time Workload Management in Clouds Using Renewables-Driven Cores. DOI: 10.1109/TC.2025.3571495 | Renewables-driven CPU cores, VM execution model and VM packing algorithm | Renewable-energy utilization, real-time latency and VM eviction reduction | Renewable-energy / greenhouse-gas focus; no four-pollutant objective established | Renewable matching over time; not primarily geographic workload shifting | Real-time workload constraints, VM allocation and criticality-aware eviction | OpenStack prototype, large-scale simulation and 14-day Azure VM arrival trace | Existing temporal-flexibility model and state-of-the-art packing algorithms | Focuses on real-time VM and renewable matching, not multi-pollutant geographic scheduling | IEEE Transactions on Computers paper and DOI checked |
| 5 | Lechowicz et al. (2025), Carbon- and Precedence-Aware Scheduling for Data Processing Clusters. DOI: 10.1145/3718958.3750478 | PCAPS and CAP scheduling approaches | Carbon footprint and job makespan | Carbon emissions / grid carbon intensity | Time-aware carbon scheduling; not a multi-region pollutant model | Task precedence and downstream completion effects | 100-node Kubernetes prototype; exact workload-trace details require full-text review | Existing scoring/probability-based approaches and carbon-agnostic scheduler wrapper | Short conference paper; does not establish SO2, NOx or PM2.5 optimization | ACM SIGCOMM and MIT DSpace final publication records checked |
| 6 | Danach et al. (2026), Carbon-Aware Scheduling in Cloud Computing Operations: A Multi-Objective Optimisation Approach. DOI: 10.1049/stg2.70056 | LSTM and gradient-boosting forecasts with MILP and epsilon-constraint optimization; rolling-horizon control | CO2 emissions, operating cost and performance | CO2 only in the reported emission objective | Both temporal and geographic workload shifting | Workload arrivals, capacity, completion deadlines and migration controls in the formulation | UK National Grid data and Google Cloud workload traces | Conventional schedulers | Focuses on carbon and cost, not a four-pollutant health-impact objective; detailed replication review remains pending | Wiley / IET Smart Grid publisher page and DOI checked |

## Closest competitors

1. Bahreini et al. (2023): geographically distributed carbon-aware workload dispatch.
2. Sukprasert et al. (2024): empirical limits of spatial and temporal carbon-aware shifting.
3. Asadov et al. (2025): review and proposed combined spatio-temporal shifting.
4. Hewage et al. (2025): renewable-aware real-time cloud workload management.
5. Lechowicz et al. (2025): carbon-aware scheduling with task-precedence constraints.
6. Danach et al. (2026): forecast-driven, multi-objective carbon and cost scheduling.

## Initial synthesis and research-gap observations

The first six papers show that carbon-aware scheduling already includes geographic placement, temporal shifting, renewable-aware resource management, workload dependencies and multi-objective cost-performance trade-offs.

The reviewed papers do not yet establish a unified scheduler that jointly optimizes CO2, SO2, NOx and PM2.5 while also considering deadlines, computing capacity and network-transfer overhead.

This is an initial observation from six papers, not a final novelty claim. More literature is required, especially on electricity-generation air pollutants, health-related environmental metrics and multi-pollutant optimization.

## Verification notes

- A verified DOI or publisher/institutional record confirms the publication identity; it does not mean every algorithm, dataset or experimental detail has been independently reproduced.
- Where the publisher abstract does not specify a dataset or baseline, the matrix explicitly leaves detailed verification pending.
- Do not interpret a carbon-only objective as a multi-pollutant objective.
- Do not claim that the proposed research is the first of its kind until the full literature search is complete.

## Additional verified literature records

| # | Citation + DOI | Method / focus | Objectives and constraints | Pollutants | Dataset / evaluation | Relevance and limitation |
|---|---|---|---|---|---|---|
| 7 | Chen et al. (2026), Spatially distributed air quality and health impacts of data center electricity demand in the United States. DOI: 10.1088/1748-9326/aebbd4 | Couples US-EGO electricity dispatch modelling with GEOS-Chem atmospheric modelling | Examines how data-centre electricity demand changes power generation, pollution exposure and health impacts; not a workload scheduler | Reports CO2, NOx and SO2 power-sector emissions, and PM2.5 and ozone air-quality impacts | 2023 US data-centre electricity demand; hourly, unit-level dispatch and atmospheric modelling | Strong environmental-impact evidence for pollutant-aware planning; does not optimize workload placement |
| 8 | Sharma et al. (2024), Sustainable energy efficient workflow classification and scheduling in geo distributed cloud datacenter. DOI: 10.1007/s43621-024-00308-0 | Unsupervised machine-learning clustering of heterogeneous cloud workloads | Classifies workloads to support energy-efficient assignment to data centres | Carbon / energy-efficiency focus; no joint multi-pollutant objective established | Google Cluster Dataset; clustering-based analysis | Relevant to workload classification and geo-distributed assignment; does not establish a four-pollutant scheduler |
| 9 | Hussain et al. (2024), An electricity price and energy-efficient workflow scheduling in geographically distributed cloud data centers. DOI: 10.1016/j.jksuci.2024.102170 | EPEE workflow scheduling; task prioritization, deadline partitioning, data-centre selection and DVFS | Energy efficiency and electricity-price optimization under workflow deadlines; considers generated and original data-transfer times | Energy / indirect emissions motivation; no explicit joint CO2, SO2, NOx and PM2.5 objective | Experimental evaluation described by the publisher; detailed dataset and baseline extraction requires full-text review | Relevant to deadlines, geographic assignment and transfer overhead; environmental objective is not multi-pollutant |
| 10 | Hogade et al. (2022), Energy and Network Aware Workload Management for Geographically Distributed Data Centers. DOI: 10.1109/TSUSC.2021.3086087 | Game-theory-based workload-management framework | Cloud operating-cost optimization considering energy, data-transfer costs and queueing delay; accounts for data-centre heterogeneity and renewable energy | Energy / renewable-energy focus; no explicit multi-pollutant objective established | Simulation-based evaluation; exact setup requires full-text review | Relevant to network-transfer and queueing constraints; not a health-oriented pollutant optimizer |
| 11 | Deadline-constrained energy-aware workflow scheduling in geographically distributed cloud data centers (2022). DOI: 10.1016/j.future.2022.02.018 | VND-based data-centre search and task-sequence adjustment, with energy-efficient assignment and DVFS | Minimizes electricity cost for workflows subject to deadlines | Energy / electricity-cost focus; no explicit multi-pollutant objective established | Comparative algorithm evaluation; detailed dataset extraction requires full-text review | Relevant to deadline-aware geographic workflow scheduling; does not establish multi-pollutant optimization |

### Scope note for the additional records

Record 7 is an environmental-impact study, not a scheduling-algorithm paper. Records 8–11 are scheduling or workload-management studies, but their publisher descriptions do not establish a unified CO2, SO2, NOx and PM2.5 optimization objective. Full-text extraction of datasets, baselines and detailed constraints remains pending where stated.
