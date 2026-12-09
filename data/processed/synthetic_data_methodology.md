\# Hybrid Environmental Dataset — Synthetic Data Methodology



\## 1. Purpose



This document describes the synthetic values used in

environmental\_factors\_hybrid.csv.



The hybrid dataset is intended for algorithm testing and project

demonstration. It is not a replacement for the verified real-data

master dataset.



\## 2. Dataset composition



The dataset contains 20 records representing five cloud-region

proxies and four pollutants: CO2, SO2, NOX and PM2.5.



\- SOURCED: 9 records copied from the verified master dataset.

\- SYNTHETIC: 11 records used to fill missing combinations.



All emission-factor values use g/kWh.



\## 3. Synthetic value origin



The 11 synthetic values were copied from the regional baseline

parameters in:



eco-scheduler/src/main/java/com/ecosched/env/SyntheticEnvData.java



The existing Java implementation defines these illustrative

regional baselines:



| Region | CO2 | SO2 | NOX | PM2.5 |

|---|---:|---:|---:|---:|

| Mumbai | 700 | 2.50 | 2.00 | 0.250 |

| Singapore | 410 | 0.02 | 0.35 | 0.020 |

| Tokyo | 480 | 0.40 | 0.45 | 0.040 |

| Frankfurt | 350 | 0.55 | 0.45 | 0.055 |

| N. Virginia | 380 | 0.30 | 0.25 | 0.030 |



Only baseline values corresponding to missing master records

were inserted into the hybrid dataset. Existing sourced values

were preserved unchanged.



\## 4. Classification



\- SOURCED: Value copied from the verified environmental master.

\- SYNTHETIC: Illustrative baseline copied from the existing Java

&#x20; synthetic environment implementation.



Synthetic records use:

\- data\_status = SYNTHETIC

\- data\_year = ILLUSTRATIVE

\- factor\_basis = JAVA\_SYNTHETIC\_BASELINE

\- methodology\_id = JAVA\_SYNTHETIC\_BASELINE\_V1



\## 5. Limitations



The synthetic values are not measurements, official grid

emission factors, or independently validated estimates.



The regional values are not proof of actual AWS data-centre

electricity supply or emissions.



The values must not be used to claim actual environmental

improvements or measured emission reductions.



The sourced records also have different years, boundaries and

factor definitions. Direct regional ranking must therefore be

interpreted cautiously.



\## 6. Intended use



The hybrid dataset is intended for:

\- Scheduler algorithm testing.

\- Multi-pollutant calculation demonstrations.

\- Software integration testing.

\- Reproducible project demonstrations.



For research conclusions about real-world emissions, use

appropriate verified and comparable environmental data.



\## 7. Original-data protection



The following files remain unchanged:



\- data/processed/environmental\_factors.csv

\- data/processed/environmental\_sources.csv

\- data/validation/data\_quality\_report.csv



The hybrid dataset is maintained separately at:



data/processed/environmental\_factors\_hybrid.csv

