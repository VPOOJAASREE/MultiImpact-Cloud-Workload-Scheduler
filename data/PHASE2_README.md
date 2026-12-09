# Phase 2 environmental data — final audited package

**Authoritative master:** `processed/environmental_factors.csv` (also mirrored to `data/environmental_factors.csv`).

**Source register:** `processed/environmental_sources.csv`.

**Validation:** `validation/data_quality_report.csv`, `validation/missing_data_report.csv`.

**Separate India coal-only dataset:** `processed/india_coal_emission_factors.csv`, with its own validation report. These values are NOT whole-grid India factors.

## Completion status
- 20 master slots inventoried (5 regions × 4 pollutants).
- 9 master values populated with source, unit, year and stated geographic/boundary caveats.
- 11 master values remain explicitly missing; blank never means zero.
- Singapore 2024 CO2 factor corrected to 400.907 g/kWh from the supplied official EMA Table T2.3 workbook.
- Two Singapore EMA workbooks archived under `raw/singapore/`.
- India coal-only SO2, NOx-as-NO2 and PM2.5 factors retained in a separate dataset.

**Phase 2 is complete as a data collection, provenance, and validation package. It is not a complete numerical four-pollutant dataset and does not support claiming complete five-region multi-pollutant coverage.** See `../docs/DATA_METHODOLOGY.md` for methodology and caveats.
