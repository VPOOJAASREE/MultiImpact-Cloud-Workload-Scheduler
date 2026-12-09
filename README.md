
# 🌱 Eco-Scheduler

### A Multi-Dimensional Environmental Optimization Framework for Adaptive Workload Orchestration in Geo-Distributed Computing Environments

<p align="center">
  <b>🌍 Sustainable Cloud Computing | Intelligent Scheduling | Multi-Pollutant Optimization</b>
</p>

---

## 🌍 Overview

Cloud computing is growing rapidly, increasing the demand for computational resources and energy consumption. Traditional cloud workload scheduling primarily focuses on execution time, resource utilization, cost, and performance. Some modern approaches also consider carbon emissions.

However, environmental sustainability extends beyond carbon dioxide (CO₂).

**Eco-Scheduler** explores a multi-dimensional environmental optimization framework that evaluates cloud workload scheduling decisions using multiple environmental indicators:

- CO₂ – Carbon Dioxide
- SO₂ – Sulphur Dioxide
- NOx – Nitrogen Oxides
- PM2.5 – Fine Particulate Matter

The framework aims to balance environmental impact with operational requirements such as execution deadlines, latency, cost, and workload constraints.

---

## 🎯 Problem Statement

Existing cloud workload scheduling approaches commonly prioritize computational performance, resource utilization, and operational cost.

Although carbon-aware scheduling has introduced environmental considerations, optimizing carbon emissions alone may not adequately represent the broader environmental impact of electricity generation and computing infrastructure.

Therefore, Eco-Scheduler investigates a scheduling framework that:

1. Considers multiple environmental indicators.
2. Evaluates workloads across different scheduling alternatives.
3. Balances environmental objectives with operational constraints.
4. Supports environmentally informed workload placement.
5. Provides comparative experimental evaluation.

---

## 💡 Proposed Solution

Eco-Scheduler introduces a multi-impact scheduling approach that evaluates environmental and operational information before making workload scheduling decisions.

The framework compares three scheduling strategies:

| Strategy | Description |
|---|---|
| Conventional Scheduler | Baseline workload scheduling |
| CarbonOnly Scheduler | Scheduling primarily based on carbon emissions |
| MultiImpact Scheduler | Proposed multi-environmental-impact approach |

---

## ✨ Key Features

### 🌿 1. Multi-Pollutant Environmental Evaluation

Evaluates four environmental indicators:

- CO₂ emissions
- SO₂ emissions
- NOx emissions
- PM2.5 emissions

### ⚙️ 2. Adaptive Workload Scheduling

The project design considers the following scheduling actions:

| Action | Purpose |
|---|---|
| RUN | Execute the workload |
| WAIT | Delay execution for a potentially better opportunity |
| TRANSFER | Transfer workload or data to another suitable region |
| MIGRATE | Relocate workload execution to another region |

*Action availability depends on the implemented scheduling module and validated test scenarios.*

### 📊 3. Comparative Evaluation

Compares Conventional, CarbonOnly, and MultiImpact scheduling strategies using environmental and operational metrics.

### 🌐 4. Geo-Distributed Environmental Awareness

Explores how environmental conditions across geographical regions can influence workload placement decisions.

### ⏱️ 5. Operational Constraint Consideration

Considers factors such as:

- Execution deadlines
- Average delay
- Network transfer overhead
- Operational cost
- Environmental impact

---

## 🏗️ System Architecture

The framework follows a modular workflow.

```mermaid
flowchart TD
    A["Workload Input"] --> B["Environmental Dataset"]
    B --> C["Data Validation and Processing"]
    A --> D["Workload Information"]
    C --> E["Environmental Factor Evaluation"]
    D --> F["Scheduling Engine"]
    E --> F
    F --> G["Conventional Scheduler"]
    F --> H["CarbonOnly Scheduler"]
    F --> I["MultiImpact Scheduler"]
    G --> J["Performance Evaluation"]
    H --> J
    I --> J
    J --> K["Environmental Comparison"]
    J --> L["Operational Metrics"]
    K --> M["Results and Visualization"]
    L --> M
```

### Workflow Explanation

1. Workload Input – Provides workload information and execution requirements.
2. Environmental Dataset – Supplies environmental emission factors.
3. Data Validation – Checks data coverage, units, missing values, and source information.
4. Environmental Evaluation – Processes environmental indicators.
5. Scheduling Engine – Evaluates scheduling alternatives.
6. Comparative Scheduling – Executes the supported scheduling strategies.
7. Performance Evaluation – Calculates environmental and operational outcomes.
8. Visualization – Presents comparative experimental results.

---

## 🧪 Environmental Dataset

Eco-Scheduler uses a hybrid environmental dataset containing sourced environmental information and synthetic illustrative values for experimental testing.

### Investigated Data Sources

| Dataset | Purpose |
|---|---|
| eGRID 2023 | US electricity-grid environmental information |
| eGRID PM emissions | Power-sector particulate emissions |
| German electricity-mix emission factors | Electricity-related pollutant emission factors |
| IGES grid emission factors | Grid emission-factor information |

### Processed Environmental Files

- `environmental_factors.csv`
- `environmental_sources.csv`
- `environmental_factors_hybrid.csv`

### Data Integrity

The project distinguishes between:

- Sourced environmental values.
- Synthetic illustrative values.
- Missing environmental information.

Missing values are not automatically interpreted as zero emissions.

**Research transparency:** Synthetic values are used for experimental testing and must not be interpreted as actual measured regional emissions.

---

## 📈 Experimental Evaluation

The framework evaluates three scheduling strategies:

1. Conventional
2. CarbonOnly
3. MultiImpact

### Environmental Metrics

| Metric | Unit |
|---|---|
| CO₂ | kg |
| SO₂ | g |
| NOx | g |
| PM2.5 | g |

### Operational Metrics

| Metric | Description |
|---|---|
| Cost | Estimated workload execution cost |
| Deadline Misses | Workloads that fail to meet deadlines |
| Average Delay | Average execution delay |
| Transfers | Number of workload or data transfers |
| Execution Performance | Scheduling and workload outcomes |

### Evaluation Objective

The experimental evaluation investigates whether multi-dimensional environmental consideration can improve estimated environmental outcomes while maintaining acceptable operational performance.

Results must be interpreted within the assumptions, data coverage, and constraints of the simulation environment.

---

## 🧠 Research Contributions

### 1. Multi-Dimensional Environmental Assessment

Expands environmental evaluation beyond carbon-only optimization by considering SO₂, NOx, and PM2.5 alongside CO₂.

### 2. Environmentally Informed Scheduling

Investigates how environmental information can influence workload scheduling and placement decisions.

### 3. Operationally Constrained Optimization

Considers environmental objectives together with deadlines, cost, latency, and transfer overhead.

### 4. Comparative Experimental Framework

Evaluates conventional, carbon-only, and multi-impact scheduling strategies under a common simulation methodology.

---

## 🛠️ Technology Stack

| Component | Technology / Approach |
|---|---|
| Programming Language | Java |
| Data Processing | CSV-based environmental data processing |
| Dataset Format | CSV, XLSX |
| Scheduling | Custom scheduling algorithms |
| Optimization | Multi-objective evaluation |
| Testing | Automated tests |
| Version Control | Git and GitHub |

*Update this section to reflect the final repository dependencies and tools.*

---

## 📂 Project Structure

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
│   ├── raw/
│   ├── processed/
│   └── environmental/
│
├── results/
│   ├── conventional/
│   ├── carbon_only/
│   └── multi_impact/
│
├── docs/
│   ├── architecture/
│   ├── research/
│   └── methodology/
│
├── README.md
└── .gitignore
```

*Illustrative logical structure. Refer to the actual repository for exact paths and filenames.*

---

## 🚀 Getting Started

### Prerequisites

- Java Development Kit (JDK)
- Git
- IntelliJ IDEA, Eclipse, or VS Code
- Required project dependencies
- Environmental CSV datasets

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### 2. Navigate to the Project

```bash
cd Eco-Scheduler
```

### 3. Open the Project

Import the repository into your Java IDE and configure the required JDK and dependencies.

### 4. Configure Environmental Data

Place the required environmental datasets in their configured project locations.

Verify that:

- File paths are correct.
- Environmental units are consistent.
- Missing values are handled explicitly.
- Synthetic values are identifiable.
- Source information is preserved.

### 5. Run the Application

Use the project's configured entry point and build instructions.

### 6. Execute Experiments

Run the supported scheduling strategies and compare their outputs using the same workload and environmental inputs.

*Exact execution commands depend on the repository's build configuration and application entry point.*

---

## 📊 Expected Output

The experimental framework is designed to generate:

- Scheduling decisions.
- Environmental emission estimates.
- Operational performance metrics.
- Comparative scheduling results.
- Experimental summaries and visualizations.

The outputs help assess environmental and operational trade-offs between the three scheduling strategies.

---

## ⚠️ Limitations

1. Environmental data coverage is incomplete for certain pollutant-region combinations.
2. Some values are synthetic and used for experimental testing.
3. The evaluation is simulation-based rather than a direct measurement of physical cloud data centers.
4. Scheduling decisions depend on the accuracy of environmental factors and model assumptions.
5. Additional testing is required to validate all scheduling actions and optimization calculations.
6. Real-world cloud deployment and live regional environmental integration remain future validation goals.

---

## 🔮 Future Enhancements

- Integration with live regional electricity-grid carbon-intensity APIs.
- Improved multi-pollutant environmental datasets.
- Real-time environmental data ingestion.
- More realistic data-center power consumption models.
- Improved workload migration and transfer cost modeling.
- Cloud orchestration integration with AWS, Azure, or GCP.
- Advanced optimization algorithms.
- Real-world workload benchmarking.
- Validation using deployed cloud infrastructure.

---

## 🌍 Real-World Applications

The framework could be explored in:

- Sustainable cloud data centers.
- Geo-distributed computing environments.
- Green cloud workload orchestration.
- Environmentally aware cloud infrastructure management.
- Sustainable distributed systems research.

---

## 🤝 Collaboration

Contributions and research improvements are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Run the available tests.
5. Commit your changes.
6. Submit a pull request for review.

```bash
git checkout -b feature/your-feature
git add .
git commit -m "Add: describe your contribution"
git push origin feature/your-feature
```

---

## 📜 Research Integrity

Eco-Scheduler is a simulation-based research framework. Environmental input provenance, synthetic assumptions, experimental methodology, and limitations should be documented clearly.

Experimental emission estimates must not be represented as direct real-world measurements.

The project aims to contribute to research and experimentation in environmentally responsible cloud workload scheduling.

---

<p align="center">
  <b>🌱 Towards Environmentally Responsible Cloud Computing</b>
  <br>
  <i>Optimize Workloads. Consider the Environment. Build a Sustainable Digital Future.</i>
</p>
