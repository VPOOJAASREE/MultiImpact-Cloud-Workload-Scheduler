
# 🌱 Eco-Scheduler

### A Multi-Dimensional Environmental Optimization Framework for Adaptive Workload Orchestration in Geo-Distributed Cloud Environments

<p align="center">
  <b>🌍 Sustainable Cloud Computing | Intelligent Scheduling | Multi-Pollutant Optimization</b>
</p>

---

## 🌍 1. Project Overview

Cloud computing is growing rapidly, increasing the demand for computational resources and electricity consumption.

Traditional cloud workload scheduling primarily focuses on execution time, resource utilization, operational cost and performance. Some modern approaches also consider carbon emissions.

However, environmental sustainability extends beyond carbon dioxide (CO₂).

**Eco-Scheduler** is a Java-based research prototype and discrete-time simulation framework that explores multi-dimensional environmental optimization for adaptive workload scheduling across geographically distributed computing environments.

The framework considers four environmental indicators:

- CO₂ – Carbon Dioxide
- SO₂ – Sulphur Dioxide
- NOx – Nitrogen Oxides
- PM2.5 – Fine Particulate Matter

It compares three scheduling strategies:

1. Conventional Scheduling
2. CarbonOnly Scheduling
3. MultiImpact Scheduling

The objective is to investigate how multiple environmental indicators can influence workload scheduling decisions while considering operational constraints such as deadlines, execution time, network availability and transfer overhead.

---

## 🎯 2. Problem Statement

Existing cloud workload scheduling approaches commonly prioritize computational performance, resource utilization and operational cost.

Carbon-aware scheduling introduces environmental considerations by using carbon intensity to influence workload execution and placement.

However, optimizing CO₂ alone may not adequately represent other electricity-related environmental impacts.

Different geographical regions and electricity-generation sources can have different pollutant emission characteristics.

Therefore, Eco-Scheduler investigates a framework that:

- Considers multiple environmental indicators.
- Evaluates workload placement across geographical regions.
- Incorporates execution and transfer energy.
- Considers deadline, capacity, network and security constraints.
- Compares environmental and operational outcomes across scheduling strategies.

---

## 💡 3. Proposed Solution

Eco-Scheduler uses a discrete-time scheduling simulator to evaluate workload execution alternatives.

For each workload, the scheduling engine generates feasible candidates and evaluates them using the configured scheduling strategy.

### Scheduling Strategies

| Strategy | Description |
|---|---|
| Conventional | Baseline non-environmental scheduling policy |
| CarbonOnly | Scheduling based on CO₂ optimization |
| MultiImpact | Scheduling using multiple environmental and operational indicators |

### Scheduling Actions

| Action | Description |
|---|---|
| RUN | Execute a workload in an eligible region and current time slot |
| WAIT | Schedule execution in a later feasible time slot |
| TRANSFER | Move workload input data or workload state to another eligible region before execution |

These are simulated scheduling actions, not actual cloud-provider workload migrations.

---

## ✨ 4. Key Features

### 🌿 Multi-Pollutant Environmental Evaluation

Evaluates four environmental indicators:

- CO₂ emissions
- SO₂ emissions
- NOx emissions
- PM2.5 emissions

### ⚙️ Adaptive Workload Scheduling

Generates and evaluates different workload placement and execution alternatives.

### 🌐 Geo-Distributed Region Modeling

The simulator uses five configured geographical region labels:

| Region | Cloud Region Label |
|---|---|
| Mumbai | ap-south-1 |
| Singapore | ap-southeast-1 |
| Tokyo | ap-northeast-1 |
| Frankfurt | eu-central-1 |
| N. Virginia | us-east-1 |

These are simulated regional labels, not measurements from actual cloud-provider data centers.

### ⏱️ Operational Constraint Handling

Considers:

- Execution deadlines
- Resource capacity
- Network bandwidth
- Network latency
- Security requirements
- Data-location restrictions
- Transfer overhead

### 📊 Comparative Performance Evaluation

Compares Conventional, CarbonOnly and MultiImpact strategies under a shared simulation framework.

### 🔬 Experimental Analysis

Supports scenario-based experiments involving:

- Deadline tightness
- Network bandwidth
- Input-data size
- Forecast uncertainty
- Transfer-energy intensity
- Pollutant ablation
- Normalization methods
- Environmental-weight sensitivity

---

## 🏗️ 5. System Architecture

```mermaid
flowchart TD
    A["Workload Generation"] --> B["Environmental Data"]
    A --> C["Workload Parameters"]
    B --> D["Environmental Data Processing"]
    C --> E["Candidate Generation"]
    D --> F["Emission and Energy Model"]
    E --> G["Feasibility Checking"]
    F --> H["Scheduling Engine"]
    G --> H
    H --> I["Conventional Scheduler"]
    H --> J["CarbonOnly Scheduler"]
    H --> K["MultiImpact Scheduler"]
    I --> L["Simulation Engine"]
    J --> L
    K --> L
    L --> M["Environmental Metrics"]
    L --> N["Operational Metrics"]
    M --> O["Comparative Analysis"]
    N --> O
    O --> P["Dashboard and Results"]
```

### Architecture Components

| Component | Responsibility |
|---|---|
| Model | Workloads, regions, network, emissions and actions |
| Environmental Data | Environmental-factor loading and processing |
| Energy Model | Execution and transfer energy estimation |
| Core Scheduling | Candidate generation, feasibility, scoring and strategies |
| Simulation | Workload generation, execution and experiments |
| Web Dashboard | Regional overview, scheduling and comparison |
| Results | Run-level and aggregated experimental outputs |

---

## 🧪 6. Environmental Dataset

Eco-Scheduler uses two distinct environmental data paths.

### A. Master Environmental Dataset

The master dataset contains 20 expected region-pollutant records:

- 5 geographical region labels.
- 4 environmental indicators.
- 9 populated records.
- 11 missing records.

Missing values are retained as unavailable rather than being treated as zero emissions.

CO₂ is the only pollutant with complete coverage across all five configured region labels in the audited master dataset.

### B. Hybrid Environmental Dataset

A separate hybrid dataset is used for four-indicator algorithm testing.

It contains:

- 9 sourced environmental records.
- 11 illustrative synthetic values.
- Four environmental indicators.

Synthetic values are explicitly identified as synthetic and are used for algorithm testing.

### Investigated Environmental Sources

| Dataset | Purpose |
|---|---|
| eGRID 2023 | US electricity-grid environmental information |
| eGRID PM emissions | Power-sector particulate emissions |
| German electricity-mix emission factors | Electricity-related pollutant factors |
| IGES grid emission factors | Grid emission-factor information |

### Processed Files

- `environmental_factors.csv`
- `environmental_sources.csv`
- `environmental_factors_hybrid.csv`

**Data integrity:** The environmental factors are geographic grid proxies, not direct AWS data-center measurements. Annual emission factors repeated across simulation slots should not be interpreted as hourly forecasts.

---

## ⚙️ 7. Energy and Emission Model

The simulator estimates environmental emissions using modeled execution energy, transfer energy and environmental emission factors.

The conceptual emission calculation is:

```text
Estimated Emissions =
Execution Energy × Regional Emission Factor
+
Transfer Energy × Applicable Transfer Emission Factor
```

The model considers:

- Workload execution energy.
- Data transfer energy.
- Regional pollutant emission factors.
- Environmental optimization weights.

The environmental factors in the hybrid dataset are expressed in g/kWh.

The resulting emission values are modeled estimates rather than direct measurements.

---

## 📈 8. Experimental Results

Eco-Scheduler compares three scheduling strategies using a shared simulation environment.

### Experiment A: Dashboard Comparison

**Configuration:**

| Parameter | Configuration |
|---|---|
| Workloads | 100 generated jobs per run |
| Random seeds | 10 |
| Scheduling strategies | 3 |
| Environmental dataset | HYBRID |
| Environmental indicators | CO₂, SO₂, NOx, PM2.5 |
| Evaluation | Dashboard strategy comparison |

### Actual Displayed Dashboard Results

The following are the displayed mean environmental totals from the recorded dashboard comparison.

| Environmental Metric | Conventional | CarbonOnly | MultiImpact |
|---|---:|---:|---:|
| CO₂ (g) | 10,791.97 | 10,252.50 | 10,427.15 |
| SO₂ (g) | 13.19 | 9.73 | 9.04 |
| NOx (g) | 15.16 | 12.47 | 12.19 |
| PM2.5 (g) | 1.71 | 1.41 | 1.32 |

### Environmental Comparison

The following percentages are calculated relative to the Conventional strategy.

| Metric | MultiImpact improvement |
|---|---:|
| CO₂ | 3.38% lower |
| SO₂ | 31.46% lower |
| NOx | 19.59% lower |
| PM2.5 | 22.81% lower |

### MultiImpact vs CarbonOnly

| Metric | MultiImpact comparison |
|---|---|
| CO₂ | 1.70% higher |
| SO₂ | 7.09% lower |
| NOx | 2.25% lower |
| PM2.5 | 6.38% lower |

### Interpretation

The dashboard comparison demonstrates that MultiImpact does not produce a uniform improvement across all environmental indicators.

Compared with CarbonOnly:

- MultiImpact has a slightly higher modeled CO₂ total.
- It produces lower modeled SO₂ emissions.
- It produces lower modeled NOx emissions.
- It produces lower modeled PM2.5 emissions.

The displayed comparison also reports higher cost and mean completion time for MultiImpact than CarbonOnly.

**Research observation:** These results illustrate the trade-off between different environmental objectives and operational performance. They do not establish that MultiImpact is universally superior.

---

## 🔬 9. Stage 5 Batch Experiment

A separate batch experiment was executed to investigate scheduling behavior under different simulation conditions.

### Experimental Configuration

| Parameter | Value |
|---|---|
| Scenario groups | 9 |
| Generated jobs per scenario | 200 |
| Random seeds | 30 |
| Scheduling strategies | Conventional, CarbonOnly, MultiImpact |
| Dataset | Hybrid |
| Environmental indicators | Four |
| Experiment type | Simulation-based |

### Scenario Groups

1. Baseline workload conditions
2. Deadline tightness
3. Network bandwidth
4. Input-data size
5. Forecast uncertainty
6. Transfer-energy intensity
7. Pollutant ablation
8. Normalization method
9. Environmental-weight sensitivity

### Generated Experiment Files

| File | Purpose |
|---|---|
| `runs.csv` | Individual experiment-run records |
| `summary.csv` | Aggregated experimental statistics |
| `paired_tests.csv` | Paired statistical comparisons |

Output directory:

```text
results_stage5_final/
```

The batch experiment generated run-level, summary and paired-comparison records.

**Important:** Numerical results from the Stage 5 batch experiment must be extracted directly from its final CSV files before reporting them. They must not be confused with the separate 100-job, 10-seed dashboard comparison above.

---

## 🧠 10. Research Contributions

### 1. Multi-Dimensional Environmental Evaluation

Investigates environmental scheduling beyond CO₂ by incorporating SO₂, NOx and PM2.5 indicators.

### 2. Adaptive Workload Scheduling

Evaluates RUN, WAIT and TRANSFER alternatives across geographically distributed region proxies.

### 3. Operational Constraint Integration

Considers deadline, capacity, network, security and data-location constraints during candidate evaluation.

### 4. Comparative Scheduling Framework

Implements three scheduling strategies under a shared simulation environment.

### 5. Experimental Sensitivity Analysis

Investigates the influence of deadline tightness, network conditions, transfer energy, pollutant selection, normalization and environmental weights.

---

## 🛠️ 11. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core application and scheduling engine |
| Maven | Build and dependency management |
| HTML | Dashboard structure |
| CSS | Dashboard styling |
| JavaScript | Dashboard interactions |
| JDK Built-in HTTP Server | Web dashboard server |
| CSV | Environmental data and experiment outputs |
| Git | Version control |
| GitHub | Source-code collaboration |

---

## 📂 12. Project Structure

```text
Eco-Scheduler/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── ...
│   │
│   └── test/
│       └── java/
│           └── ...
│
├── data/
│   ├── environmental/
│   ├── regions/
│   └── network/
│
├── docs/
│   ├── architecture/
│   ├── algorithm/
│   └── research/
│
├── results/
├── results_phase5/
├── results_modeled/
├── results_stage5_final/
│
├── pom.xml
├── README.md
└── .gitignore
```

The directory names above describe the project's logical organization. Refer to the actual repository for the complete package and file structure.

---

## 🚀 13. Getting Started

### Prerequisites

- Java JDK 21
- Apache Maven
- Git
- IntelliJ IDEA, Eclipse or VS Code

### Step 1: Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### Step 2: Navigate to the Project

```bash
cd Eco-Scheduler
```

### Step 3: Build the Project

```bash
mvn clean package
```

### Step 4: Run the Application

Use the configured Java application entry point or packaged JAR according to the project instructions.

### Step 5: Execute Experiments

The experiment interface supports scenario-based execution.

Example configuration:

```bash
java -jar target/eco-scheduler-1.0.0.jar experiments --data ..\data --env-dataset hybrid --jobs 200 --seeds 30 --out ..\results_stage5_final
```

The exact command depends on the working directory and project configuration.

---

## ⚠️ 14. Limitations

1. The master environmental dataset has incomplete pollutant coverage.
2. The hybrid dataset contains 11 synthetic illustrative values.
3. The simulation uses national grid factors as geographical proxies rather than data-center-specific measurements.
4. Energy, transfer, network and workload parameters include modeled assumptions.
5. The simulator does not reproduce all production cloud infrastructure behavior.
6. The framework does not execute actual AWS, Azure or GCP workload migration.
7. Environmental optimization weights and normalization choices influence scheduling decisions.
8. Further validation is required before making real-world environmental performance claims.

---

## 🔮 15. Future Enhancements

- Integration of live regional grid-emission data.
- Improved multi-pollutant dataset coverage.
- Real-time environmental data ingestion.
- More realistic data-center power models.
- Improved network and transfer-energy estimation.
- Cloud workload orchestration integration.
- Advanced multi-objective optimization algorithms.
- Real-world workload benchmarking.
- Validation using deployed cloud infrastructure.

---

## 🌍 16. Potential Applications

Eco-Scheduler could be explored in:

- Sustainable cloud data centers.
- Geo-distributed computing.
- Green cloud workload orchestration.
- Environmentally aware workload placement.
- Sustainable distributed systems research.

---

## 🤝 17. Collaboration

Contributions and research improvements are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Run the available tests.
5. Commit your changes.
6. Submit a pull request.

Example:

```bash
git checkout -b feature/your-feature
git add .
git commit -m "Add: describe your contribution"
git push origin feature/your-feature
```

---

## 📜 18. Research Integrity

Eco-Scheduler is a simulation-based research prototype.

Environmental data provenance, synthetic assumptions, emission-model boundaries, experimental configurations and limitations are documented to support transparent research evaluation.

The displayed dashboard results are modeled simulation outputs and must not be interpreted as direct measurements of real-world cloud data-center emissions.

The project aims to investigate environmentally responsible workload scheduling through multi-dimensional environmental evaluation.

---

<p align="center">
  <b>🌱 Eco-Scheduler</b>
  <br>
  <i>Optimize Workloads. Consider Every Environmental Impact.</i>
  <br><br>
  <b>Towards a More Sustainable Cloud Computing Future.</b>
</p>
