# Stage 2 Final Audit — Environmental Dataset

**Project:** A Constraint-Aware Multi-Pollutant Optimization Framework for Adaptive Workload Scheduling in Geo-Distributed Cloud Environments  
**Audit date:** 9 December 2026  
**Stage:** 2 — Environmental Dataset Audit and Enrichment  
**Status:** Audit and validation completed; 11 data gaps remain open.

## 1. Audit scope

Stage 2 reviewed the environmental master dataset, source register, validation reports, source provenance, pollutant coverage, and available supplementary research data.

The five represented cloud-region labels are:

- AWS Mumbai (`ap-south-1`)
- AWS Singapore (`ap-southeast-1`)
- AWS Tokyo (`ap-northeast-1`)
- AWS Frankfurt (`eu-central-1`)
- AWS US East / N. Virginia (`us-east-1`)

These are geographic proxies. They do not establish the actual electricity supply, datacenter electricity mix, or measured AWS emissions.

## 2. Master dataset

Authoritative file: `data/processed/environmental_factors.csv`

The dataset contains 20 slots: five regions multiplied by four pollutants (CO2, SO2, NOX and PM2.5).

All populated `value` fields use g/kWh. Blank values represent missing information, never zero.

### Verified coverage

| Pollutant | Total slots | Populated | Missing |
|---|---:|---:|---:|
| CO2 | 5 | 5 | 0 |
| SO2 | 5 | 2 | 3 |
| NOX | 5 | 1 | 4 |
| PM2.5 | 5 | 1 | 4 |
| **Total** | **20** | **9** | **11** |

The dataset is an audited inventory, not a complete numerical matrix.

## 3. Source and boundary findings

The inspected sources support the following entries and qualifications:

- **India:** CEA FY2023-24 national grid CO2 factor, 727 g/kWh. This is a national proxy, not a Mumbai-specific datacenter factor.
- **Singapore:** EMA 2024 grid generation CO2 factor, 400.907 g/kWh. This is a national generation-based factor.
- **Japan:** METI/ANRE FY2024 CO2 intensity, 450 g/kWh. This is consumption-side and should not be treated as directly equivalent to generation-output factors.
- **Germany:** UBA 2021 national electricity-mix factors: CO2 = 374.71340129 g/kWh and SO2 = 0.19628032 g/kWh. The inspected NO2 value is not NOX; PM10 is not PM2.5.
- **United States:** EPA eGRID SRVC candidate factors: CO2 = 269.17033061, SO2 = 0.06894604 and NOX = 0.12791305 g/kWh for 2023; PM2.5 = 0.02236210 g/kWh from 2021 supplemental data. SRVC-to-AWS `us-east-1` mapping remains provisional.

The dataset therefore contains different source years, geographic boundaries and factor definitions. Regional rankings must not be presented as if all factors were directly comparable.

## 4. Supplementary India coal dataset

Separate file: `data/processed/india_coal_emission_factors.csv`

The supplementary research estimates for 2022 coal and lignite generation are:

| Pollutant | Factor | Unit |
|---|---:|---|
| SO2 | 5.51 | g/kWh |
| NOx as NO2 | 4.07 | g/kWh |
| PM2.5 | 0.68 | g/kWh |

These are coal-generation research estimates, not whole-grid India factors. The PM2.5 estimate assumes 90% removal in the cited study. They have therefore been kept separate from the whole-grid master dataset.

## 5. Validation results

The following read-only checks were completed:

1. The processed master CSV and root-level mirror have identical SHA-256 hashes:
   `121AC537F1B85B26958F01CE5D09551EA7587FF8FBB8E3DA89D925F93E9E90A5`
2. No duplicate region-pollutant combinations were found in the 20 master records.
3. The master dataset contains 20 records.
4. Pollutant coverage was verified as 9 populated and 11 missing slots.
5. The data-quality report contains 20 rows: 9 OFFICIAL and 11 MISSING.
6. The missing-data report contains 11 issues, all marked OPEN.
7. All 9 populated master values reference source IDs present in the source register.
8. The source register contains 11 records and 10 unique source IDs. Duplicate source records were retained for traceability.
9. All 20 master `data_status` values match the corresponding quality-report `data_status` values.
10. The separate India coal quality report contains three entries marked `PASS_SOURCE_TABLE_TRANSCRIPTION`.

These checks establish structural consistency and recorded provenance. They do not independently prove every source's scientific comparability or every cloud-region mapping.

## 6. Missing-data policy

The 11 unresolved slots remain documented in:

`data/validation/missing_data_report.csv`

They must remain blank until a directly comparable verified factor is available or a separate region-specific estimation model is designed and independently validated.

Do not:
- Replace missing values with zero.
- Substitute NO2 for NOX.
- Substitute PM10 for PM2.5.
- Substitute coal-only factors for whole-grid factors.
- Mix generation-side and consumption-side factors without explicit qualification.
- Treat geographic cloud-region labels as proof of datacenter electricity sourcing.

Synthetic values may be used for algorithm testing only when clearly labelled and never represented as measured emissions reductions.

## 7. Authoritative Stage 2 files

- `data/processed/environmental_factors.csv` — authoritative master dataset.
- `data/environmental_factors.csv` — root-level mirror.
- `data/environmental_sources.csv` — source register.
- `data/validation/data_quality_report.csv` — master data-quality report.
- `data/validation/missing_data_report.csv` — unresolved data issues.
- `data/processed/india_coal_emission_factors.csv` — separate coal-only research estimates.
- `data/validation/india_coal_data_quality_report.csv` — coal dataset transcription and structure check.
- `data/validation/source_audit_log.csv` — source audit history.
- `data/raw/` — archived source workbooks.
- `docs/DATA_METHODOLOGY.md` — detailed data methodology.

Older factor files and generated estimates are retained for traceability and are not authoritative Stage 2 master data.

## 8. Stage 2 conclusion

The environmental dataset audit, source review, supplementary research-data separation, and structural validation are complete.

Stage 2 is considered complete as an **audit and evidence-based enrichment stage**, not as completion of a full multi-pollutant dataset.

The master dataset still has 11 open pollutant gaps. Consequently, later experiments must disclose incomplete pollutant coverage and must not claim complete four-pollutant optimization from the current master dataset.

The next research stages should address the literature review, scheduler improvements, experimental validation, and research-paper preparation while preserving these data limitations.
