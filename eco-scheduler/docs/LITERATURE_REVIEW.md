## 1. Scope and review method

This review examines peer-reviewed research on (i) energy- and
carbon-aware datacenter scheduling, (ii) spatial and temporal workload
shifting in geo-distributed facilities, (iii) multi-objective cloud
scheduling, and (iv) environmental accounting relevant to
electricity-consuming computing.

A paper is retained only where a publisher, DOI landing page, or
institutional record exposed bibliographic metadata and a DOI or stable
publication record during this review. Where the publisher page could
not be fully opened by the research interface, that limitation is
explicitly noted. The matrix is a structured first-pass review, not a
systematic review: it does not claim exhaustive Scopus/IEEE/ACM
coverage, and full-text methods were not available for every record.

**Important screening rule:** "Pollutants" below means pollutants
explicitly optimized or quantified by the scheduling paper. "Carbon"
means CO₂/CO₂e or grid carbon intensity. A paper about energy efficiency
or air pollution generally is not treated as multi-pollutant scheduling
unless the paper actually integrates those quantities into its
scheduling decision.

## 2. Search log

  ------------------------------------------------------------------------------------
  Date              Database / source Query / search theme   Outcome
  ----------------- ----------------- ---------------------- -------------------------
  2026-12-09        IEEE Xplore       geo-distributed        Publisher records
                                      data-center workload   identified for CAGE and
                                      management;            energy/network-aware
                                      energy/network-aware   workload management
                                      scheduling;            
                                      carbon-aware           
                                      scheduling             

  2026-12-09        ACM /             GreenSlot;             DOI and
                    institutional     CarbonScaler;          publisher/institutional
                    repositories      carbon-aware temporal  records identified
                                      and spatial workload   
                                      shifting               

  2026-12-09        Elsevier          green datacenter       Publisher records
                    ScienceDirect     scheduling;            identified
                                      geo-distributed        
                                      workload transfer;     
                                      multi-objective energy 
                                      scheduling             

  2026-12-09        IET / Wiley       carbon-aware           DOI/publisher record
                                      multi-objective cloud  identified
                                      scheduling             

  2026-12-09        IBM Research      carbon-aware workload  Institutional publication
                                      dispatcher             record identified

  2026-12-09        SpringerLink      carbon-aware           Publisher record
                                      scheduling and         identified
                                      uncertainty            
  ------------------------------------------------------------------------------------

## 3. Comparison matrix

Legend: **CO₂** = carbon metric; **Energy** = energy use/renewable
matching; **Other pollutants** = SO₂, NOₓ, PM₂.₅ or other air pollutants
explicitly optimized. "Not stated in publisher abstract" means the
abstract/record inspected did not establish the detail; it is not
evidence that the full paper lacks it.

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
         \# Citation + DOI / publisher record                                                                     Algorithm / approach     Objectives          Pollutants /       Space / time       Constraints /      Dataset /         Limitation relevant to   Verification
                                                                                                                                                               environmental      shifting           operational        evaluation        Eco-Scheduler            
                                                                                                                                                               metric                                factors                                                       
  --------- ----------------------------------------------------------------------------------------------------- ------------------------ ------------------- ------------------ ------------------ ------------------ ----------------- ------------------------ -------------------
          1 Goiri et al. (2011), "GreenSlot: Scheduling Energy Consumption in Green Datacenters." SC '11.         Forecast-driven batch    Maximize renewable  Renewable energy / Temporal           Job deadlines;     Production        Single datacenter /      DOI and
            https://doi.org/10.1145/2063384.2063411                                                               scheduler                use; meet deadlines energy; no                            grid fallback      scientific and    renewable matching; not  institutional
                                                                                                                                                               multi-pollutant                                          data-processing   geo-distributed          publication record
                                                                                                                                                               objective stated                                         workloads, per    multi-pollutant          checked
                                                                                                                                                                                                                        publication       optimization             
                                                                                                                                                                                                                        record                                     

          2 Goiri et al. (2015), "Matching Renewable Energy Supply and Demand in Green Datacenters." Ad Hoc       GreenSlot                Renewable           Renewable energy / Temporal           Job deadlines;     Three scientific  Renewable-energy         Elsevier publisher
            Networks 25(B), 520--534. https://doi.org/10.1016/j.adhoc.2014.11.012                                 renewable-aware          utilization and     energy; no                            grid fallback      workloads and one scheduling rather than   record checked
                                                                                                                  scheduler                energy cost         multi-pollutant                                          data-processing   joint pollutant-aware    
                                                                                                                                                               objective stated                                         workload          regional scheduling      

          3 CAGE authors (2016), "A Distributed Framework for Carbon and Cost Aware Geographical Job Scheduling   Distributed ADMM-based   Carbon footprint    Carbon footprint;  Spatial            Renewable          Simulation and    Strong geographical      IEEE Xplore record
            in a Hybrid Data Center Infrastructure." IEEE ICAC. https://doi.org/10.1109/ICAC.2016.21              resource management      and cost            no SO₂/NOₓ/PM₂.₅                      availability,      system experiment competitor, but not a    checked
                                                                                                                                                               scheduling                            electricity price,                   four-pollutant           
                                                                                                                                                               objective stated                      colocation tenant                    scheduling objective     
                                                                                                                                                                                                     energy                                                        

          4 "Energy and Network Aware Workload Management for Geographically Distributed Data Centers." IEEE      Game-theoretic workload  Operating cost      Energy and network Spatial            Transfer cost,     Simulation        Closely relevant to      IEEE publisher
            Transactions on Sustainable Computing 7(2), 400--413 (2022).                                          management                                   cost; no                              queueing delay,                      transfer/network         search record
            https://doi.org/10.1109/TSUSC.2021.3086087                                                                                                         multi-pollutant                       heterogeneity,                       accounting; primary      checked
                                                                                                                                                               objective stated                      cooling,                             objective is cost, not   
                                                                                                                                                                                                     interference,                        multi-pollutant impact   
                                                                                                                                                                                                     pricing                                                       

          5 Radovanović et al. (2023), "Carbon-Aware Computing for Datacenters." IEEE Transactions on Power       Google                   Reduce              CO₂ / grid carbon  Temporal across    Daily capacity     Google production Production carbon-aware  DOI and
            Systems 38(2), 1270--1280. https://doi.org/10.1109/TPWRS.2022.3173250                                 Carbon-Intelligent       electricity-based   intensity          datacenter         preservation;      fleet data        temporal control; does   bibliographic
                                                                                                                  Compute Management;      carbon and power                       clusters           workload                             not establish joint      record checked
                                                                                                                  risk-aware optimization  infrastructure                                            flexibility;                         SO₂/NOₓ/PM₂.₅ scheduling 
                                                                                                                  and virtual capacity     costs                                                     forecast risk                                                 
                                                                                                                  curves                                                                                                                                           

          6 Bahreini, Tantawi & Youssef (2023), "A Carbon-aware Workload Dispatcher in Cloud Computing Systems."  Randomized-rounding      Carbon-aware        CO₂ / carbon       Spatial and        Resource           Real-world data;  Direct competitor for    IBM Research
            IEEE CLOUD 2023. IBM Research record:                                                                 approximation and        placement and       intensity          temporal           availability;      experimental      carbon-aware geographic  publication page
            https://research.ibm.com/publications/a-carbon-aware-workload-dispatcher-in-cloud-computing-systems   sample-based algorithm   scheduling                                                computational      analysis          placement; not           checked
                                                                                                                                                                                                     complexity                           multi-pollutant          

          7 Hanafy et al. (2023), "CarbonScaler: Leveraging Cloud Workload Elasticity for Optimizing              Elasticity-aware carbon  Reduce carbon       CO₂ / carbon       Temporal; workload Completion-time    Real-world        Carbon-focused and uses  ACM DOI search
            Carbon-Efficiency." Proceedings of the ACM on Measurement and Analysis of Computing Systems 7(3),     scheduling; Kubernetes   without extending   intensity          scaling            flexibility;       applications      elasticity rather than   record checked
            Article 57. https://doi.org/10.1145/3626788                                                           prototype                completion time                                           application                          joint regional pollutant 
                                                                                                                                                                                                     elasticity                           accounting               

          8 Sukprasert et al. (2024), "On the Limitations of Carbon-Aware Temporal and Spatial Workload Shifting  Data-driven upper-bound  Quantify practical  CO₂ / carbon       Spatial and        Batch vs           Carbon intensity  Important caution:       MIT institutional
            in the Cloud." EuroSys '24. https://doi.org/10.1145/3627703.3650079                                   and policy analysis      carbon-shifting     intensity          temporal           interactive        from 123 regions; practical benefits can   record with DOI and
                                                                                                                                           potential                                                 workload           broad workload    be limited; simple       final-publication
                                                                                                                                                                                                     characteristics,   analysis          policies may capture     details checked
                                                                                                                                                                                                     deadlines and SLOs                   much of the gain         

          9 Materwala & Ismail (2022), "Performance and Energy-Aware Bi-Objective Tasks Scheduling for Cloud Data Evolutionary             Performance and     Energy; no         Not stated as      QoS / performance  Realistic cloud   Supports multi-objective Elsevier article
            Centers." Procedia Computer Science 197, 238--246. https://doi.org/10.1016/j.procs.2021.12.137        multi-objective          energy              specific pollutant geo-temporal                          dataset           optimization precedent,  page opened; title,
                                                                                                                  algorithm using                              objective          shifting                                                but not regional         authors, DOI and
                                                                                                                  performance counters                         established                                                                carbon/pollutant         abstract checked
                                                                                                                                                                                                                                          optimization             

         10 "F2S-WSS: A Forecast-Driven Two-Stage Workload Scheduling Scheme for Carbon-Aware Geo-Distributed     Forecast-driven          Wind-power use and  CO₂ / carbon       Geo-distributed    Forecasting and    Publisher         Carbon/renewable         Elsevier publisher
            Data Centers with Wind Power Integration." Sustainable Computing: Informatics and Systems 48 (2025),  two-stage scheduling;    carbon reduction    emissions          spatial and        renewable          abstract reports  focused; does not        record checked
            101216. https://doi.org/10.1016/j.suscom.2025.101216                                                  offline optimization and                                        temporal           availability       carbon            establish                
                                                                                                                  online correction                                               allocation                            reductions;       multi-pollutant          
                                                                                                                                                                                                                        detailed dataset  scheduling               
                                                                                                                                                                                                                        requires                                   
                                                                                                                                                                                                                        full-text                                  
                                                                                                                                                                                                                        inspection                                 

         11 Han et al. (2026), "Distributionally Robust Co-Optimization of Computing Workloads and Renewable      Column-and-constraint    Cost, renewable     Renewable/energy   Spatial and        Renewable          Publisher         Multi-element system     Elsevier publisher
            Energy Uncertainties in Geo-Distributed Data Centers Considering Multi-Element Influences." Energy    generation and ADMM      utilization and     impacts; no        temporal           uncertainty,       abstract reports  coordination is          record checked
            Conversion and Management: X. https://doi.org/10.1016/j.ecmx.2025.101432                                                       uncertainty-aware   four-pollutant                        thermal awareness, geo-distributed   relevant, but pollutants 
                                                                                                                                           coordination        objective                             task transmission  case study        are not shown as         
                                                                                                                                                               established                                                                scheduling objectives    

         12 Ruparel (2026), "Carbon-Aware Scheduling and Distributionally Robust Optimization for Cloud Systems:  Distributionally robust  Carbon, energy cost CO₂ / carbon       Spatial/temporal   Forecast           Publisher         Recent carbon-aware      Springer publisher
            Forecasting, Battery Storage, and Adaptive Ambiguity Refinement." Journal of Cloud Computing 15,      optimization with        and risk            footprint          cloud scheduling   uncertainty,       abstract /        uncertainty competitor;  record checked
            Article 84. https://doi.org/10.1186/s13677-026-00904-7                                                forecasting and battery                                                            storage and risk   article record    no multi-pollutant       
                                                                                                                  storage                                                                                                                 objective established    

         13 Danach et al. (2026), "Carbon-Aware Scheduling in Cloud Computing Operations: A Multi-Objective       Forecasting with         Operational cost    GHG / carbon; no   Spatial and        Forecasting and    Publisher         Direct multi-objective   IET/Wiley DOI
            Optimisation Approach." IET Smart Grid 9(1), e70056. https://doi.org/10.1049/stg2.70056               adaptive rolling-horizon and greenhouse-gas  specific           temporal           rolling-horizon    abstract          carbon/cost competitor;  record checked
                                                                                                                  multi-objective          emissions           SO₂/NOₓ/PM₂.₅                         control            describes dynamic not demonstrated as      
                                                                                                                  optimization                                 optimization                                             scheduling        multi-pollutant          
                                                                                                                                                               established                                              framework         scheduling               

         14 Zhou et al. (2024), "Energy-Aware Coordinated Operation Strategy of Geographically Distributed Data   Coordinated              Electricity         Energy; no         Geographic         Coordination among Publisher         Geographic coordination  Elsevier publisher
            Centers." International Journal of Electrical Power & Energy Systems 159, 110032.                     optimization; Nash       operating cost      pollutant          coordination       data centers and   abstract          precedent, but not       record checked
            https://doi.org/10.1016/j.ijepes.2024.110032                                                          bargaining profit                            objective                             scheduling methods                   emissions-led scheduling 
                                                                                                                  sharing                                      established                                                                                         

         15 Guo et al. (2025), "Integrated Management of Workloads and Energy System for Data Centers." Energy,   Integrated IT-workload   Cross-sectoral      Energy-system      Workload transfer  Workload           Publisher         Relevant to transfer     Elsevier publisher
            136400. https://doi.org/10.1016/j.energy.2025.136400                                                  and energy-system        operational         impacts; pollutant / system           heterogeneity and  abstract          consequences and energy  record checked
                                                                                                                  management               optimization        objectives not     coordination       energy dispatch                      coupling;                
                                                                                                                                                               established in                                                             pollutant-aware          
                                                                                                                                                               inspected abstract                                                         job-level decision is    
                                                                                                                                                                                                                                          not established          

         16 "Online Energy Conservation Scheduling for Geo-Distributed Data Centers with Hybrid Data-Driven and   Deep reinforcement       Energy conservation Energy / renewable Spatial-temporal   Workload and       Publisher         Advanced online          Elsevier publisher
            Knowledge-Driven Approach." Energy 322 (2025), 135714. https://doi.org/10.1016/j.energy.2025.135714   learning with imitation  and operating cost  integration; no    migration          renewable          abstract reports  scheduling competitor;   record checked
                                                                                                                  learning (DAgger)                            four-pollutant                        uncertainty;       Google data and   not a multi-pollutant    
                                                                                                                                                               objective stated                      queueing           IEEE 33-node test emissions scheduler      
                                                                                                                                                                                                                        system                                     

         17 "Energy-Aware Scheduling of Jobs and Data in Geo-Distributed Data Centers." IEEE Transactions on      Markov decision          Energy consumption  Energy; no         Spatial job/data   Data locality,     Simulation        Highly relevant to data  IEEE Xplore
            Industry Applications (Early Access, 2026). https://doi.org/10.1109/TIA.2026.3675218                  process + Boolean linear and data-aware      pollutant          placement          routing paths,                       movement and routing     publisher search
                                                                                                                  programming; hybrid      scheduling          objective stated                      network topology                     constraints; not         record checked
                                                                                                                  reinforcement                                                                                                           multi-pollutant          
                                                                                                                  learning/optimization                                                                                                                            

         18 "Carbon-Aware Scheduling and Distributionally Robust Optimization for Cloud Systems." IEEE CLOUD      Distributionally robust  Energy cost,        CO₂ / carbon       Cloud scheduling   Latency penalties  Publisher         Strong uncertainty-aware IEEE Xplore
            2025. https://doi.org/10.1109/CLOUDCOM67567.2025.11331352                                             optimization             carbon, latency and footprint          under uncertainty  and risk exposure  abstract          multi-objective          publisher search
                                                                                                                                           risk                                                                                           competitor; pollutant    record checked
                                                                                                                                                                                                                                          scope appears            
                                                                                                                                                                                                                                          carbon-only              

         19 Selvaraj et al. (2025 online / 2026 issue), "Multi-Objective Job Scheduling in Green Cloud with Big   Hybrid                   Multi-objective job Energy; no         Cloud job          Big-data MapReduce Publisher record  Energy-oriented          SAGE publisher
            Data: A Hybrid Heuristic Approach for Minimizing Energy in Datacenters." Intelligent Decision         firefly--water-strider   scheduling and      pollutant          scheduling;        scheduling                           green-cloud scheduling,  record checked
            Technologies 20(1), 257--276. https://doi.org/10.1177/18724981251399735                               optimization             energy minimization objective          geo-temporal scope                                      not verified as          
                                                                                                                                                               established        not established                                         carbon/pollutant-aware   

         20 "Carbon-Aware Mapping and Scheduling for Deadline-Constrained Workflows." Euro-Par 2026 proceedings   Carbon-aware mapping and Carbon and          CO₂ / carbon       Temporal shifting; Workflow deadlines KIT institutional Close deadline-aware     Institutional
            (published online 2026; proceedings volume 2027). https://doi.org/10.1007/978-3-032-35251-4_19        workflow scheduling      deadline-aware      intensity          heterogeneous      and node           publication       carbon scheduling        record with DOI and
                                                                                                                                           workflow placement                     compute            heterogeneity      record            competitor; does not     proceedings details
                                                                                                                                                                                  environment                                             establish                checked
                                                                                                                                                                                                                                          multi-pollutant          
                                                                                                                                                                                                                                          optimization             
  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

## 4. Findings from the comparison

### 4.1 What is already established

1.  **Temporal shifting is established.** GreenSlot and Google's
    Carbon-Intelligent Compute Management show that flexible work can be
    scheduled around renewable availability or lower-carbon periods,
    subject to deadlines and capacity.
2.  **Geographic carbon-aware placement is established.** CAGE and the
    carbon-aware workload dispatcher demonstrate spatial placement based
    on carbon/renewable conditions and resource availability.
3.  **Transfer/network costs cannot be ignored.** Energy- and
    network-aware workload management, and joint job/data scheduling,
    show that data movement, routing, queueing and transfer costs
    materially affect geographic decisions.
4.  **Carbon-aware shifting has practical limits.** Sukprasert et
    al. quantify limits across many regions and workload classes; this
    means the proposed study must not assume large gains.
5.  **Multi-objective scheduling is established.** Existing work jointly
    optimizes energy, performance, cost, latency, renewable use or risk.
    Multi-objective optimization itself is not a novelty claim.
6.  **Uncertainty-aware carbon scheduling is active.** Recent
    distributionally robust and forecast-driven work means uncertainty
    handling alone should not be claimed as novel.

### 4.2 What this review does not yet prove

The inspected publisher records do **not** prove that no prior paper has
integrated CO₂, SO₂, NOₓ and PM₂.₅ into operational workload scheduling.
A broader systematic search and full-text inspection are still needed
before making a "first" or "no prior work" claim.

The matrix currently includes energy-only and carbon-only papers because
they are important competing approaches, not because they already
perform multi-pollutant scheduling.

## 5. Closest competitors

The following studies are the closest competitors or methodological precedents identified in this first-pass review. The comparison describes only what the inspected publisher, DOI or institutional records support. Questions requiring full-text inspection are explicitly left open.

| Competitor | Established overlap | Eco-Scheduler comparison to investigate |
|---|---|---|
| **Health-Informed Computing (Han et al., 2026)** — *Health-Informed Computing: Estimating and Addressing the Public Health Impact of Data Centers*. arXiv:2412.06288; the authors' publication page lists a 2026 *Communications of the ACM* publication. https://arxiv.org/abs/2412.06288 | Models data-center air-pollutant emissions and public-health impacts, and proposes incorporating public-health impacts into data-center resource management across space and time. | Verify job-level decision granularity, pollutant species and emission boundaries, deadline/capacity/security/data-residency constraints, transfer overhead, and missing/uncertain data treatment. |
| **CAGE (2016)** — “A Distributed Framework for Carbon and Cost Aware Geographical Job Scheduling in a Hybrid Data Center Infrastructure.” https://doi.org/10.1109/ICAC.2016.21 | Geographic carbon- and cost-aware workload scheduling. | Test whether additional compatible pollutant indicators change placement after transfer and feasibility costs are included. |
| **Energy and Network Aware Workload Management (2022)**. https://doi.org/10.1109/TSUSC.2021.3086087 | Jointly considers datacenter energy/network costs, transfer costs and queueing in geographically distributed workload management. | Compare transfer/network accounting and determine whether environmental benefits remain after these costs are considered. |
| **Carbon-Aware Computing for Datacenters (Radovanović et al., 2023)**. https://doi.org/10.1109/TPWRS.2022.3173250 | Production carbon-aware workload control with forecasts and capacity curves. | Compare temporal decisions and feasibility under additional pollutant indicators. |
| **A Carbon-aware Workload Dispatcher in Cloud Computing Systems (Bahreini et al., 2023)**. https://research.ibm.com/publications/a-carbon-aware-workload-dispatcher-in-cloud-computing-systems | Carbon-aware geographic workload placement with resource availability. | Compare the breadth of the environmental objective and operational constraints. |
| **CarbonScaler (Hanafy et al., 2023)**. https://doi.org/10.1145/3626788 | Carbon-aware batch workload scheduling using workload elasticity. | Compare elasticity-based scaling with the RUN/WAIT/TRANSFER action set. |
| **Sukprasert et al. (2024), “On the Limitations of Carbon-Aware Temporal and Spatial Workload Shifting in the Cloud.”** https://doi.org/10.1145/3627703.3650079 | Analyzes practical limits of spatial and temporal carbon-aware workload shifting. | Use its findings to frame realistic expectations and examine workload-class and deadline sensitivity. |
| **F2S-WSS (2025)** — forecast-driven two-stage carbon-aware scheduling for geo-distributed datacenters with wind power integration. https://doi.org/10.1016/j.suscom.2025.101216 | Forecast-driven carbon/renewable scheduling in geo-distributed datacenters. | Compare forecast and rolling-decision assumptions; full-text details require inspection. |
| **Danach et al. (2026), “Carbon-Aware Scheduling in Cloud Computing Operations: A Multi-Objective Optimisation Approach.”** https://doi.org/10.1049/stg2.70056 | Multi-objective carbon and operational-cost scheduling. | Test whether additional pollutant indicators provide decision value beyond carbon and cost. |
| **Ruparel (2026), “Carbon-Aware Scheduling and Distributionally Robust Optimization for Cloud Systems.”** https://doi.org/10.1186/s13677-026-00904-7 | Carbon, energy cost, latency and risk under uncertainty. | Compare treatment of forecast uncertainty and incomplete environmental-factor coverage. |
| **Energy-Aware Scheduling of Jobs and Data in Geo-Distributed Data Centers (2026).** https://doi.org/10.1109/TIA.2026.3675218 | Joint job/data scheduling with routing and topology constraints. | Compare transfer feasibility and network modeling, including whether transfer emissions are counted without double counting. |

**Competitor interpretation:** Health-Informed Computing is a particularly important overlap and must be examined in full before final novelty claims. The current records do not establish whether it uses the same job-level RUN/WAIT/TRANSFER formulation or the same set of hard constraints as Eco-Scheduler. Do not infer that a feature is absent merely because it is not described in an abstract.

## 6. Research gap

Existing research has established energy-aware scheduling, renewable-energy matching, carbon-aware temporal workload shifting, geographic carbon-aware placement, multi-objective cloud scheduling, and transfer-aware workload management. Health-Informed Computing also demonstrates the importance of incorporating air-pollution and public-health impacts into data-center resource management across space and time. Therefore, neither multi-objective scheduling nor the general concept of pollution-aware computing is claimed as novel.

**Provisional, testable research gap:** Determine whether a transparent, job-level scheduler that evaluates CO₂ alongside compatible SO₂, NOₓ and PM₂.₅ electricity-related emission indicators can change feasible RUN, WAIT and TRANSFER decisions in geo-distributed cloud settings, while explicitly accounting for transfer energy, time and cost and preserving hard deadline, capacity, network, security and data-residency constraints under incomplete environmental-factor coverage.

The investigation focuses on the combined effect of multi-pollutant indicators, transfer-aware accounting and hard operational constraints on workload scheduling decisions. Missing or incomparable environmental factors must remain explicitly unavailable rather than being treated as zero.

This gap is **provisional** until full-text comparison with Health-Informed Computing and the other closest competitors is complete. It is not a claim that Eco-Scheduler is the first or only multi-pollutant or pollution-aware computing framework.

## 7. Research questions and hypotheses

### Research questions

**RQ1.** For identical workloads and hard constraints, how do conventional, CO₂-only and multi-impact scheduling differ in modeled environmental indicators, operating cost, deadline success and transfer overhead?

**RQ2.** Where comparable SO₂, NOₓ and PM₂.₅ factors are available, do they change eligible regional choices relative to CO₂-only scheduling?

**RQ3.** How does explicit transfer energy, time and cost change the net benefit and feasibility of TRANSFER decisions?

**RQ4.** How do deadline slack, capacity, network contention, security and data-residency constraints alter the feasible RUN/WAIT/TRANSFER choices?

**RQ5.** How sensitive are outcomes to missing factors, proxy data, source-year mismatch and objective weights?

### Hypotheses

**H1.** When eligible regions have different pollutant profiles, adding compatible pollutant indicators can change some scheduling choices relative to a CO₂-only baseline; this does not imply that every change improves every metric.

**H2.** Explicit transfer accounting will reject or downgrade some transfers that appear beneficial when only destination-region operational emissions are considered.

**H3.** The benefit of shifting is conditional on workload flexibility, regional variation, transfer overhead and deadline slack; universal improvement is not assumed.

**H4.** Results will be less robust when environmental factors are missing, incomparable or represented by uncertain proxies; reporting coverage and sensitivity will expose this dependence.

These hypotheses are testable and do not assume that the proposed method will always outperform its baselines.

## 8. Proposed contributions

The following are candidate contributions to be evaluated, not verified novelty claims:

1. **Constraint-aware action evaluation:** a common RUN/WAIT/TRANSFER decision process that filters infeasible options before environmental scoring.
2. **Transfer-aware accounting:** inclusion of transfer energy, time, cost and associated emissions, with an explicit rule against double counting.
3. **Multi-impact evaluation:** evaluation of CO₂ and additional air-pollutant indicators only where definitions, units, system boundaries and data coverage are compatible.
4. **Data-quality-aware operation:** preservation of missing values as missing; clear labeling of official, proxy and synthetic factors; and disclosure of coverage and uncertainty.
5. **Controlled comparison:** comparison of conventional, CO₂-only and proposed scheduling variants under matched workloads, constraints, seeds and baselines.
6. **Reproducible evaluation:** reporting of deadline success, cost, latency, transfer overhead, environmental indicators, sensitivity and ablation results rather than reporting carbon reduction alone.

A single combined “pollution score” must not be formed by adding raw pollutant masses with incompatible units. Any aggregate environmental score requires a justified normalization or characterization method and sensitivity analysis.

## 9. Important project-specific limitations

1.  The project README states that the currently globally complete
    environmental coverage is CO₂ only; SO₂, NOₓ and PM₂.₅ are missing
    for several regions and are disabled/reported as NA. Therefore, the
    present implementation cannot claim complete four-pollutant
    optimization across all five regions.
2.  The project README labels region pricing/PUE/egress values as
    illustrative and network values as assumptions. These cannot be
    presented as measured provider data.
3.  Annual environmental factors repeated across hourly simulation slots
    are not hourly forecasts.
4.  Existing synthetic results demonstrate simulator mechanics, not
    real-world environmental improvements.
5.  Do not combine pollutant masses with incompatible units into one raw
    sum. Any aggregate environmental score requires a justified
    normalization/characterization method and sensitivity analysis.
6.  Do not equate ambient concentration or AQI with emission factors in
    g/kWh.
7.  The current literature matrix summarizes publisher abstracts/records
    where full text was not available. Full-text method and limitation
    fields should be expanded before journal submission.

## 10. Stage 3 completion checklist

## 10. Stage 3 completion and publication-readiness

| Requirement | Status |
|---|---|
| Search log populated | First-pass search log completed; exact search strings and result counts should be recorded for a systematic review. |
| 20 papers with DOI or publisher records | 20 records retained in the comparison matrix; bibliographic metadata and publication status still require a final audit. |
| Publisher/DOI records checked | Checked as indicated in the matrix; some publisher pages were available only through indexed records. |
| Detailed comparison matrix | First-pass complete; method, dataset, baseline and limitation fields require full-text verification. |
| Closest competitors identified | First-pass complete; Health-Informed Computing is included as a key competitor. |
| Research gap | Revised, narrow and provisional; full-text validation remains. |
| Research questions and hypotheses | Drafted as testable questions and hypotheses. |
| Candidate contributions | Defined; novelty is not yet established. |
| Full-text methods and limitations | **Not complete** for all 20 records. |
| Final IEEE-ready references | Requires final author, title, venue, year, DOI and citation-style audit. |

### Remaining work before publication

- Read the full texts of the closest competitors, especially Health-Informed Computing, CAGE, the carbon-aware workload dispatcher, transfer-aware workload management, and the closest multi-objective and uncertainty-aware schedulers.
- Confirm each record's authors, title, venue, year, DOI and publication status against the publisher or institutional record.
- Verify algorithms, datasets, baselines, constraints and limitations against the full papers; do not infer absence from an abstract.
- Record exact query strings, databases, search dates, result counts, screening decisions and exclusion reasons if the review is to be described as systematic.
- Complete IEEE-formatted references and ensure each in-text citation maps to a verified reference.
- Revisit novelty only after competitor verification; avoid “first,” “only” and “no prior work” claims without documented evidence.

**Stage 3 outcome:** The literature-review working draft, 20-record comparison matrix, closest-competitor analysis, provisional research gap, research questions, hypotheses and candidate contributions are consolidated in this document. It is suitable as a project-stage literature-review deliverable, but it is not a completed systematic review or publication-final literature review until the remaining full-text and citation checks are complete.
# Stage 3 --- Literature Review and Research Gap

**Project:** Eco-Scheduler\
**Research title:** A Constraint-Aware Multi-Pollutant Optimization
Framework for Adaptive Workload Scheduling in Geo-Distributed Cloud
Environments\
**Prepared:** 9 December 2026\
**Status:** Working research output --- not yet publication-final

## 1. Scope and review method

This review examines peer-reviewed research on (i) energy- and
carbon-aware datacenter scheduling, (ii) spatial and temporal workload
shifting in geo-distributed facilities, (iii) multi-objective cloud
scheduling, and (iv) environmental accounting relevant to
electricity-consuming computing.

A paper is retained only where a publisher, DOI landing page, or
institutional record exposed bibliographic metadata and a DOI or stable
publication record during this review. Where the publisher page could
not be fully opened by the research interface, that limitation is
explicitly noted. The matrix is a structured first-pass review, not a
systematic review: it does not claim exhaustive Scopus/IEEE/ACM
coverage, and full-text methods were not available for every record.

**Important screening rule:** "Pollutants" below means pollutants
explicitly optimized or quantified by the scheduling paper. "Carbon"
means CO₂/CO₂e or grid carbon intensity. A paper about energy efficiency
or air pollution generally is not treated as multi-pollutant scheduling
unless the paper actually integrates those quantities into its
scheduling decision.

## 2. Search log

  ------------------------------------------------------------------------------------
  Date              Database / source Query / search theme   Outcome
  ----------------- ----------------- ---------------------- -------------------------
  2026-12-09        IEEE Xplore       geo-distributed        Publisher records
                                      data-center workload   identified for CAGE and
                                      management;            energy/network-aware
                                      energy/network-aware   workload management
                                      scheduling;            
                                      carbon-aware           
                                      scheduling             

  2026-12-09        ACM /             GreenSlot;             DOI and
                    institutional     CarbonScaler;          publisher/institutional
                    repositories      carbon-aware temporal  records identified
                                      and spatial workload   
                                      shifting               

  2026-12-09        Elsevier          green datacenter       Publisher records
                    ScienceDirect     scheduling;            identified
                                      geo-distributed        
                                      workload transfer;     
                                      multi-objective energy 
                                      scheduling             

  2026-12-09        IET / Wiley       carbon-aware           DOI/publisher record
                                      multi-objective cloud  identified
                                      scheduling             

  2026-12-09        IBM Research      carbon-aware workload  Institutional publication
                                      dispatcher             record identified

  2026-12-09        SpringerLink      carbon-aware           Publisher record
                                      scheduling and         identified
                                      uncertainty            
  ------------------------------------------------------------------------------------

## 3. Comparison matrix

Legend: **CO₂** = carbon metric; **Energy** = energy use/renewable
matching; **Other pollutants** = SO₂, NOₓ, PM₂.₅ or other air pollutants
explicitly optimized. "Not stated in publisher abstract" means the
abstract/record inspected did not establish the detail; it is not
evidence that the full paper lacks it.

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
         \# Citation + DOI / publisher record                                                                     Algorithm / approach     Objectives          Pollutants /       Space / time       Constraints /      Dataset /         Limitation relevant to   Verification
                                                                                                                                                               environmental      shifting           operational        evaluation        Eco-Scheduler            
                                                                                                                                                               metric                                factors                                                       
  --------- ----------------------------------------------------------------------------------------------------- ------------------------ ------------------- ------------------ ------------------ ------------------ ----------------- ------------------------ -------------------
          1 Goiri et al. (2011), "GreenSlot: Scheduling Energy Consumption in Green Datacenters." SC '11.         Forecast-driven batch    Maximize renewable  Renewable energy / Temporal           Job deadlines;     Production        Single datacenter /      DOI and
            https://doi.org/10.1145/2063384.2063411                                                               scheduler                use; meet deadlines energy; no                            grid fallback      scientific and    renewable matching; not  institutional
                                                                                                                                                               multi-pollutant                                          data-processing   geo-distributed          publication record
                                                                                                                                                               objective stated                                         workloads, per    multi-pollutant          checked
                                                                                                                                                                                                                        publication       optimization             
                                                                                                                                                                                                                        record                                     

          2 Goiri et al. (2015), "Matching Renewable Energy Supply and Demand in Green Datacenters." Ad Hoc       GreenSlot                Renewable           Renewable energy / Temporal           Job deadlines;     Three scientific  Renewable-energy         Elsevier publisher
            Networks 25(B), 520--534. https://doi.org/10.1016/j.adhoc.2014.11.012                                 renewable-aware          utilization and     energy; no                            grid fallback      workloads and one scheduling rather than   record checked
                                                                                                                  scheduler                energy cost         multi-pollutant                                          data-processing   joint pollutant-aware    
                                                                                                                                                               objective stated                                         workload          regional scheduling      

          3 CAGE authors (2016), "A Distributed Framework for Carbon and Cost Aware Geographical Job Scheduling   Distributed ADMM-based   Carbon footprint    Carbon footprint;  Spatial            Renewable          Simulation and    Strong geographical      IEEE Xplore record
            in a Hybrid Data Center Infrastructure." IEEE ICAC. https://doi.org/10.1109/ICAC.2016.21              resource management      and cost            no SO₂/NOₓ/PM₂.₅                      availability,      system experiment competitor, but not a    checked
                                                                                                                                                               scheduling                            electricity price,                   four-pollutant           
                                                                                                                                                               objective stated                      colocation tenant                    scheduling objective     
                                                                                                                                                                                                     energy                                                        

          4 "Energy and Network Aware Workload Management for Geographically Distributed Data Centers." IEEE      Game-theoretic workload  Operating cost      Energy and network Spatial            Transfer cost,     Simulation        Closely relevant to      IEEE publisher
            Transactions on Sustainable Computing 7(2), 400--413 (2022).                                          management                                   cost; no                              queueing delay,                      transfer/network         search record
            https://doi.org/10.1109/TSUSC.2021.3086087                                                                                                         multi-pollutant                       heterogeneity,                       accounting; primary      checked
                                                                                                                                                               objective stated                      cooling,                             objective is cost, not   
                                                                                                                                                                                                     interference,                        multi-pollutant impact   
                                                                                                                                                                                                     pricing                                                       

          5 Radovanović et al. (2023), "Carbon-Aware Computing for Datacenters." IEEE Transactions on Power       Google                   Reduce              CO₂ / grid carbon  Temporal across    Daily capacity     Google production Production carbon-aware  DOI and
            Systems 38(2), 1270--1280. https://doi.org/10.1109/TPWRS.2022.3173250                                 Carbon-Intelligent       electricity-based   intensity          datacenter         preservation;      fleet data        temporal control; does   bibliographic
                                                                                                                  Compute Management;      carbon and power                       clusters           workload                             not establish joint      record checked
                                                                                                                  risk-aware optimization  infrastructure                                            flexibility;                         SO₂/NOₓ/PM₂.₅ scheduling 
                                                                                                                  and virtual capacity     costs                                                     forecast risk                                                 
                                                                                                                  curves                                                                                                                                           

          6 Bahreini, Tantawi & Youssef (2023), "A Carbon-aware Workload Dispatcher in Cloud Computing Systems."  Randomized-rounding      Carbon-aware        CO₂ / carbon       Spatial and        Resource           Real-world data;  Direct competitor for    IBM Research
            IEEE CLOUD 2023. IBM Research record:                                                                 approximation and        placement and       intensity          temporal           availability;      experimental      carbon-aware geographic  publication page
            https://research.ibm.com/publications/a-carbon-aware-workload-dispatcher-in-cloud-computing-systems   sample-based algorithm   scheduling                                                computational      analysis          placement; not           checked
                                                                                                                                                                                                     complexity                           multi-pollutant          

          7 Hanafy et al. (2023), "CarbonScaler: Leveraging Cloud Workload Elasticity for Optimizing              Elasticity-aware carbon  Reduce carbon       CO₂ / carbon       Temporal; workload Completion-time    Real-world        Carbon-focused and uses  ACM DOI search
            Carbon-Efficiency." Proceedings of the ACM on Measurement and Analysis of Computing Systems 7(3),     scheduling; Kubernetes   without extending   intensity          scaling            flexibility;       applications      elasticity rather than   record checked
            Article 57. https://doi.org/10.1145/3626788                                                           prototype                completion time                                           application                          joint regional pollutant 
                                                                                                                                                                                                     elasticity                           accounting               

          8 Sukprasert et al. (2024), "On the Limitations of Carbon-Aware Temporal and Spatial Workload Shifting  Data-driven upper-bound  Quantify practical  CO₂ / carbon       Spatial and        Batch vs           Carbon intensity  Important caution:       MIT institutional
            in the Cloud." EuroSys '24. https://doi.org/10.1145/3627703.3650079                                   and policy analysis      carbon-shifting     intensity          temporal           interactive        from 123 regions; practical benefits can   record with DOI and
                                                                                                                                           potential                                                 workload           broad workload    be limited; simple       final-publication
                                                                                                                                                                                                     characteristics,   analysis          policies may capture     details checked
                                                                                                                                                                                                     deadlines and SLOs                   much of the gain         

          9 Materwala & Ismail (2022), "Performance and Energy-Aware Bi-Objective Tasks Scheduling for Cloud Data Evolutionary             Performance and     Energy; no         Not stated as      QoS / performance  Realistic cloud   Supports multi-objective Elsevier article
            Centers." Procedia Computer Science 197, 238--246. https://doi.org/10.1016/j.procs.2021.12.137        multi-objective          energy              specific pollutant geo-temporal                          dataset           optimization precedent,  page opened; title,
                                                                                                                  algorithm using                              objective          shifting                                                but not regional         authors, DOI and
                                                                                                                  performance counters                         established                                                                carbon/pollutant         abstract checked
                                                                                                                                                                                                                                          optimization             

         10 "F2S-WSS: A Forecast-Driven Two-Stage Workload Scheduling Scheme for Carbon-Aware Geo-Distributed     Forecast-driven          Wind-power use and  CO₂ / carbon       Geo-distributed    Forecasting and    Publisher         Carbon/renewable         Elsevier publisher
            Data Centers with Wind Power Integration." Sustainable Computing: Informatics and Systems 48 (2025),  two-stage scheduling;    carbon reduction    emissions          spatial and        renewable          abstract reports  focused; does not        record checked
            101216. https://doi.org/10.1016/j.suscom.2025.101216                                                  offline optimization and                                        temporal           availability       carbon            establish                
                                                                                                                  online correction                                               allocation                            reductions;       multi-pollutant          
                                                                                                                                                                                                                        detailed dataset  scheduling               
                                                                                                                                                                                                                        requires                                   
                                                                                                                                                                                                                        full-text                                  
                                                                                                                                                                                                                        inspection                                 

         11 Han et al. (2026), "Distributionally Robust Co-Optimization of Computing Workloads and Renewable      Column-and-constraint    Cost, renewable     Renewable/energy   Spatial and        Renewable          Publisher         Multi-element system     Elsevier publisher
            Energy Uncertainties in Geo-Distributed Data Centers Considering Multi-Element Influences." Energy    generation and ADMM      utilization and     impacts; no        temporal           uncertainty,       abstract reports  coordination is          record checked
            Conversion and Management: X. https://doi.org/10.1016/j.ecmx.2025.101432                                                       uncertainty-aware   four-pollutant                        thermal awareness, geo-distributed   relevant, but pollutants 
                                                                                                                                           coordination        objective                             task transmission  case study        are not shown as         
                                                                                                                                                               established                                                                scheduling objectives    

         12 Ruparel (2026), "Carbon-Aware Scheduling and Distributionally Robust Optimization for Cloud Systems:  Distributionally robust  Carbon, energy cost CO₂ / carbon       Spatial/temporal   Forecast           Publisher         Recent carbon-aware      Springer publisher
            Forecasting, Battery Storage, and Adaptive Ambiguity Refinement." Journal of Cloud Computing 15,      optimization with        and risk            footprint          cloud scheduling   uncertainty,       abstract /        uncertainty competitor;  record checked
            Article 84. https://doi.org/10.1186/s13677-026-00904-7                                                forecasting and battery                                                            storage and risk   article record    no multi-pollutant       
                                                                                                                  storage                                                                                                                 objective established    

         13 Danach et al. (2026), "Carbon-Aware Scheduling in Cloud Computing Operations: A Multi-Objective       Forecasting with         Operational cost    GHG / carbon; no   Spatial and        Forecasting and    Publisher         Direct multi-objective   IET/Wiley DOI
            Optimisation Approach." IET Smart Grid 9(1), e70056. https://doi.org/10.1049/stg2.70056               adaptive rolling-horizon and greenhouse-gas  specific           temporal           rolling-horizon    abstract          carbon/cost competitor;  record checked
                                                                                                                  multi-objective          emissions           SO₂/NOₓ/PM₂.₅                         control            describes dynamic not demonstrated as      
                                                                                                                  optimization                                 optimization                                             scheduling        multi-pollutant          
                                                                                                                                                               established                                              framework         scheduling               

         14 Zhou et al. (2024), "Energy-Aware Coordinated Operation Strategy of Geographically Distributed Data   Coordinated              Electricity         Energy; no         Geographic         Coordination among Publisher         Geographic coordination  Elsevier publisher
            Centers." International Journal of Electrical Power & Energy Systems 159, 110032.                     optimization; Nash       operating cost      pollutant          coordination       data centers and   abstract          precedent, but not       record checked
            https://doi.org/10.1016/j.ijepes.2024.110032                                                          bargaining profit                            objective                             scheduling methods                   emissions-led scheduling 
                                                                                                                  sharing                                      established                                                                                         

         15 Guo et al. (2025), "Integrated Management of Workloads and Energy System for Data Centers." Energy,   Integrated IT-workload   Cross-sectoral      Energy-system      Workload transfer  Workload           Publisher         Relevant to transfer     Elsevier publisher
            136400. https://doi.org/10.1016/j.energy.2025.136400                                                  and energy-system        operational         impacts; pollutant / system           heterogeneity and  abstract          consequences and energy  record checked
                                                                                                                  management               optimization        objectives not     coordination       energy dispatch                      coupling;                
                                                                                                                                                               established in                                                             pollutant-aware          
                                                                                                                                                               inspected abstract                                                         job-level decision is    
                                                                                                                                                                                                                                          not established          

         16 "Online Energy Conservation Scheduling for Geo-Distributed Data Centers with Hybrid Data-Driven and   Deep reinforcement       Energy conservation Energy / renewable Spatial-temporal   Workload and       Publisher         Advanced online          Elsevier publisher
            Knowledge-Driven Approach." Energy 322 (2025), 135714. https://doi.org/10.1016/j.energy.2025.135714   learning with imitation  and operating cost  integration; no    migration          renewable          abstract reports  scheduling competitor;   record checked
                                                                                                                  learning (DAgger)                            four-pollutant                        uncertainty;       Google data and   not a multi-pollutant    
                                                                                                                                                               objective stated                      queueing           IEEE 33-node test emissions scheduler      
                                                                                                                                                                                                                        system                                     

         17 "Energy-Aware Scheduling of Jobs and Data in Geo-Distributed Data Centers." IEEE Transactions on      Markov decision          Energy consumption  Energy; no         Spatial job/data   Data locality,     Simulation        Highly relevant to data  IEEE Xplore
            Industry Applications (Early Access, 2026). https://doi.org/10.1109/TIA.2026.3675218                  process + Boolean linear and data-aware      pollutant          placement          routing paths,                       movement and routing     publisher search
                                                                                                                  programming; hybrid      scheduling          objective stated                      network topology                     constraints; not         record checked
                                                                                                                  reinforcement                                                                                                           multi-pollutant          
                                                                                                                  learning/optimization                                                                                                                            

         18 "Carbon-Aware Scheduling and Distributionally Robust Optimization for Cloud Systems." IEEE CLOUD      Distributionally robust  Energy cost,        CO₂ / carbon       Cloud scheduling   Latency penalties  Publisher         Strong uncertainty-aware IEEE Xplore
            2025. https://doi.org/10.1109/CLOUDCOM67567.2025.11331352                                             optimization             carbon, latency and footprint          under uncertainty  and risk exposure  abstract          multi-objective          publisher search
                                                                                                                                           risk                                                                                           competitor; pollutant    record checked
                                                                                                                                                                                                                                          scope appears            
                                                                                                                                                                                                                                          carbon-only              

         19 Selvaraj et al. (2025 online / 2026 issue), "Multi-Objective Job Scheduling in Green Cloud with Big   Hybrid                   Multi-objective job Energy; no         Cloud job          Big-data MapReduce Publisher record  Energy-oriented          SAGE publisher
            Data: A Hybrid Heuristic Approach for Minimizing Energy in Datacenters." Intelligent Decision         firefly--water-strider   scheduling and      pollutant          scheduling;        scheduling                           green-cloud scheduling,  record checked
            Technologies 20(1), 257--276. https://doi.org/10.1177/18724981251399735                               optimization             energy minimization objective          geo-temporal scope                                      not verified as          
                                                                                                                                                               established        not established                                         carbon/pollutant-aware   

         20 "Carbon-Aware Mapping and Scheduling for Deadline-Constrained Workflows." Euro-Par 2026 proceedings   Carbon-aware mapping and Carbon and          CO₂ / carbon       Temporal shifting; Workflow deadlines KIT institutional Close deadline-aware     Institutional
            (published online 2026; proceedings volume 2027). https://doi.org/10.1007/978-3-032-35251-4_19        workflow scheduling      deadline-aware      intensity          heterogeneous      and node           publication       carbon scheduling        record with DOI and
                                                                                                                                           workflow placement                     compute            heterogeneity      record            competitor; does not     proceedings details
                                                                                                                                                                                  environment                                             establish                checked
                                                                                                                                                                                                                                          multi-pollutant          
                                                                                                                                                                                                                                          optimization             
  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

## 4. Findings from the comparison

### 4.1 What is already established

1.  **Temporal shifting is established.** GreenSlot and Google's
    Carbon-Intelligent Compute Management show that flexible work can be
    scheduled around renewable availability or lower-carbon periods,
    subject to deadlines and capacity.
2.  **Geographic carbon-aware placement is established.** CAGE and the
    carbon-aware workload dispatcher demonstrate spatial placement based
    on carbon/renewable conditions and resource availability.
3.  **Transfer/network costs cannot be ignored.** Energy- and
    network-aware workload management, and joint job/data scheduling,
    show that data movement, routing, queueing and transfer costs
    materially affect geographic decisions.
4.  **Carbon-aware shifting has practical limits.** Sukprasert et
    al. quantify limits across many regions and workload classes; this
    means the proposed study must not assume large gains.
5.  **Multi-objective scheduling is established.** Existing work jointly
    optimizes energy, performance, cost, latency, renewable use or risk.
    Multi-objective optimization itself is not a novelty claim.
6.  **Uncertainty-aware carbon scheduling is active.** Recent
    distributionally robust and forecast-driven work means uncertainty
    handling alone should not be claimed as novel.

### 4.2 What this review does not yet prove

The inspected publisher records do **not** prove that no prior paper has
integrated CO₂, SO₂, NOₓ and PM₂.₅ into operational workload scheduling.
A broader systematic search and full-text inspection are still needed
before making a "first" or "no prior work" claim.

The matrix currently includes energy-only and carbon-only papers because
they are important competing approaches, not because they already
perform multi-pollutant scheduling.

## 5. Closest competitors

The following studies are the closest competitors or methodological precedents identified in this first-pass review. The comparison describes only what the inspected publisher, DOI or institutional records support. Questions requiring full-text inspection are explicitly left open.

| Competitor | Established overlap | Eco-Scheduler comparison to investigate |
|---|---|---|
| **Health-Informed Computing (Han et al., 2026)** — *Health-Informed Computing: Estimating and Addressing the Public Health Impact of Data Centers*. arXiv:2412.06288; the authors' publication page lists a 2026 *Communications of the ACM* publication. https://arxiv.org/abs/2412.06288 | Models data-center air-pollutant emissions and public-health impacts, and proposes incorporating public-health impacts into data-center resource management across space and time. | Verify job-level decision granularity, pollutant species and emission boundaries, deadline/capacity/security/data-residency constraints, transfer overhead, and missing/uncertain data treatment. |
| **CAGE (2016)** — “A Distributed Framework for Carbon and Cost Aware Geographical Job Scheduling in a Hybrid Data Center Infrastructure.” https://doi.org/10.1109/ICAC.2016.21 | Geographic carbon- and cost-aware workload scheduling. | Test whether additional compatible pollutant indicators change placement after transfer and feasibility costs are included. |
| **Energy and Network Aware Workload Management (2022)**. https://doi.org/10.1109/TSUSC.2021.3086087 | Jointly considers datacenter energy/network costs, transfer costs and queueing in geographically distributed workload management. | Compare transfer/network accounting and determine whether environmental benefits remain after these costs are considered. |
| **Carbon-Aware Computing for Datacenters (Radovanović et al., 2023)**. https://doi.org/10.1109/TPWRS.2022.3173250 | Production carbon-aware workload control with forecasts and capacity curves. | Compare temporal decisions and feasibility under additional pollutant indicators. |
| **A Carbon-aware Workload Dispatcher in Cloud Computing Systems (Bahreini et al., 2023)**. https://research.ibm.com/publications/a-carbon-aware-workload-dispatcher-in-cloud-computing-systems | Carbon-aware geographic workload placement with resource availability. | Compare the breadth of the environmental objective and operational constraints. |
| **CarbonScaler (Hanafy et al., 2023)**. https://doi.org/10.1145/3626788 | Carbon-aware batch workload scheduling using workload elasticity. | Compare elasticity-based scaling with the RUN/WAIT/TRANSFER action set. |
| **Sukprasert et al. (2024), “On the Limitations of Carbon-Aware Temporal and Spatial Workload Shifting in the Cloud.”** https://doi.org/10.1145/3627703.3650079 | Analyzes practical limits of spatial and temporal carbon-aware workload shifting. | Use its findings to frame realistic expectations and examine workload-class and deadline sensitivity. |
| **F2S-WSS (2025)** — forecast-driven two-stage carbon-aware scheduling for geo-distributed datacenters with wind power integration. https://doi.org/10.1016/j.suscom.2025.101216 | Forecast-driven carbon/renewable scheduling in geo-distributed datacenters. | Compare forecast and rolling-decision assumptions; full-text details require inspection. |
| **Danach et al. (2026), “Carbon-Aware Scheduling in Cloud Computing Operations: A Multi-Objective Optimisation Approach.”** https://doi.org/10.1049/stg2.70056 | Multi-objective carbon and operational-cost scheduling. | Test whether additional pollutant indicators provide decision value beyond carbon and cost. |
| **Ruparel (2026), “Carbon-Aware Scheduling and Distributionally Robust Optimization for Cloud Systems.”** https://doi.org/10.1186/s13677-026-00904-7 | Carbon, energy cost, latency and risk under uncertainty. | Compare treatment of forecast uncertainty and incomplete environmental-factor coverage. |
| **Energy-Aware Scheduling of Jobs and Data in Geo-Distributed Data Centers (2026).** https://doi.org/10.1109/TIA.2026.3675218 | Joint job/data scheduling with routing and topology constraints. | Compare transfer feasibility and network modeling, including whether transfer emissions are counted without double counting. |

**Competitor interpretation:** Health-Informed Computing is a particularly important overlap and must be examined in full before final novelty claims. The current records do not establish whether it uses the same job-level RUN/WAIT/TRANSFER formulation or the same set of hard constraints as Eco-Scheduler. Do not infer that a feature is absent merely because it is not described in an abstract.

## 6. Research gap

Existing research has established energy-aware scheduling, renewable-energy matching, carbon-aware temporal workload shifting, geographic carbon-aware placement, multi-objective cloud scheduling, and transfer-aware workload management. Health-Informed Computing also demonstrates the importance of incorporating air-pollution and public-health impacts into data-center resource management across space and time. Therefore, neither multi-objective scheduling nor the general concept of pollution-aware computing is claimed as novel.

**Provisional, testable research gap:** Determine whether a transparent, job-level scheduler that evaluates CO₂ alongside compatible SO₂, NOₓ and PM₂.₅ electricity-related emission indicators can change feasible RUN, WAIT and TRANSFER decisions in geo-distributed cloud settings, while explicitly accounting for transfer energy, time and cost and preserving hard deadline, capacity, network, security and data-residency constraints under incomplete environmental-factor coverage.

The investigation focuses on the combined effect of multi-pollutant indicators, transfer-aware accounting and hard operational constraints on workload scheduling decisions. Missing or incomparable environmental factors must remain explicitly unavailable rather than being treated as zero.

This gap is **provisional** until full-text comparison with Health-Informed Computing and the other closest competitors is complete. It is not a claim that Eco-Scheduler is the first or only multi-pollutant or pollution-aware computing framework.

## 7. Research questions and hypotheses

### Research questions

**RQ1.** For identical workloads and hard constraints, how do conventional, CO₂-only and multi-impact scheduling differ in modeled environmental indicators, operating cost, deadline success and transfer overhead?

**RQ2.** Where comparable SO₂, NOₓ and PM₂.₅ factors are available, do they change eligible regional choices relative to CO₂-only scheduling?

**RQ3.** How does explicit transfer energy, time and cost change the net benefit and feasibility of TRANSFER decisions?

**RQ4.** How do deadline slack, capacity, network contention, security and data-residency constraints alter the feasible RUN/WAIT/TRANSFER choices?

**RQ5.** How sensitive are outcomes to missing factors, proxy data, source-year mismatch and objective weights?

### Hypotheses

**H1.** When eligible regions have different pollutant profiles, adding compatible pollutant indicators can change some scheduling choices relative to a CO₂-only baseline; this does not imply that every change improves every metric.

**H2.** Explicit transfer accounting will reject or downgrade some transfers that appear beneficial when only destination-region operational emissions are considered.

**H3.** The benefit of shifting is conditional on workload flexibility, regional variation, transfer overhead and deadline slack; universal improvement is not assumed.

**H4.** Results will be less robust when environmental factors are missing, incomparable or represented by uncertain proxies; reporting coverage and sensitivity will expose this dependence.

These hypotheses are testable and do not assume that the proposed method will always outperform its baselines.

## 8. Proposed contributions

The following are candidate contributions to be evaluated, not verified novelty claims:

1. **Constraint-aware action evaluation:** a common RUN/WAIT/TRANSFER decision process that filters infeasible options before environmental scoring.
2. **Transfer-aware accounting:** inclusion of transfer energy, time, cost and associated emissions, with an explicit rule against double counting.
3. **Multi-impact evaluation:** evaluation of CO₂ and additional air-pollutant indicators only where definitions, units, system boundaries and data coverage are compatible.
4. **Data-quality-aware operation:** preservation of missing values as missing; clear labeling of official, proxy and synthetic factors; and disclosure of coverage and uncertainty.
5. **Controlled comparison:** comparison of conventional, CO₂-only and proposed scheduling variants under matched workloads, constraints, seeds and baselines.
6. **Reproducible evaluation:** reporting of deadline success, cost, latency, transfer overhead, environmental indicators, sensitivity and ablation results rather than reporting carbon reduction alone.

A single combined “pollution score” must not be formed by adding raw pollutant masses with incompatible units. Any aggregate environmental score requires a justified normalization or characterization method and sensitivity analysis.

## 9. Important project-specific limitations

1.  The project README states that the currently globally complete
    environmental coverage is CO₂ only; SO₂, NOₓ and PM₂.₅ are missing
    for several regions and are disabled/reported as NA. Therefore, the
    present implementation cannot claim complete four-pollutant
    optimization across all five regions.
2.  The project README labels region pricing/PUE/egress values as
    illustrative and network values as assumptions. These cannot be
    presented as measured provider data.
3.  Annual environmental factors repeated across hourly simulation slots
    are not hourly forecasts.
4.  Existing synthetic results demonstrate simulator mechanics, not
    real-world environmental improvements.
5.  Do not combine pollutant masses with incompatible units into one raw
    sum. Any aggregate environmental score requires a justified
    normalization/characterization method and sensitivity analysis.
6.  Do not equate ambient concentration or AQI with emission factors in
    g/kWh.
7.  The current literature matrix summarizes publisher abstracts/records
    where full text was not available. Full-text method and limitation
    fields should be expanded before journal submission.

## 10. Stage 3 completion checklist

## 10. Stage 3 completion and publication-readiness

| Requirement | Status |
|---|---|
| Search log populated | First-pass search log completed; exact search strings and result counts should be recorded for a systematic review. |
| 20 papers with DOI or publisher records | 20 records retained in the comparison matrix; bibliographic metadata and publication status still require a final audit. |
| Publisher/DOI records checked | Checked as indicated in the matrix; some publisher pages were available only through indexed records. |
| Detailed comparison matrix | First-pass complete; method, dataset, baseline and limitation fields require full-text verification. |
| Closest competitors identified | First-pass complete; Health-Informed Computing is included as a key competitor. |
| Research gap | Revised, narrow and provisional; full-text validation remains. |
| Research questions and hypotheses | Drafted as testable questions and hypotheses. |
| Candidate contributions | Defined; novelty is not yet established. |
| Full-text methods and limitations | **Not complete** for all 20 records. |
| Final IEEE-ready references | Requires final author, title, venue, year, DOI and citation-style audit. |

### Remaining work before publication

- Read the full texts of the closest competitors, especially Health-Informed Computing, CAGE, the carbon-aware workload dispatcher, transfer-aware workload management, and the closest multi-objective and uncertainty-aware schedulers.
- Confirm each record's authors, title, venue, year, DOI and publication status against the publisher or institutional record.
- Verify algorithms, datasets, baselines, constraints and limitations against the full papers; do not infer absence from an abstract.
- Record exact query strings, databases, search dates, result counts, screening decisions and exclusion reasons if the review is to be described as systematic.
- Complete IEEE-formatted references and ensure each in-text citation maps to a verified reference.
- Revisit novelty only after competitor verification; avoid “first,” “only” and “no prior work” claims without documented evidence.

**Stage 3 outcome:** The literature-review working draft, 20-record comparison matrix, closest-competitor analysis, provisional research gap, research questions, hypotheses and candidate contributions are consolidated in this document. It is suitable as a project-stage literature-review deliverable, but it is not a completed systematic review or publication-final literature review until the remaining full-text and citation checks are complete.
