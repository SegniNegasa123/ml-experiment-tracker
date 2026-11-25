# MLET: Machine Learning Experiment Tracker

![Build](https://github.com/<SegniNegasa123>/ml-experiment-tracker/actions/workflows/build.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange)
![License](https://img.shields.io/badge/License-MIT-blue)

A lightweight Java application for recording, running, and comparing machine learning experiments. It uses no external libraries.

## Overview

When people train machine learning models, they try many settings and usually lose track of which one worked best. MLET keeps every experiment in one organized place. It can also run small experiments itself, so every saved result is real, reproducible, and easy to compare.

## Features

- [ ] Load datasets from CSV files (Iris, Wine)
- [ ] Train and evaluate models: k-Nearest Neighbors, Gaussian Naive Bayes
- [ ] Record each experiment: model, parameters, data split, metrics, training time, notes
- [ ] Metrics: accuracy, macro precision, recall, F1-score, confusion matrix
- [ ] Search by model or dataset, sort by metric, compare experiments side by side
- [ ] Persistent storage in plain text files
- [ ] Export a summary report as CSV

## Example session (planned, illustrative)

```text
=== MLET: Machine Learning Experiment Tracker ===
1. Run new experiment
2. List experiments
3. Compare experiments
4. Exit
> 1
Dataset: iris.csv | Model: k-NN | k = 5 | Split: 80/20
Experiment #3 saved.
```

## Getting Started

**Requirements:** JDK 17 or newer, Git.

```bash
git clone https://github.com/<SegniNegasa123>/ml-experiment-tracker.git
cd ml-experiment-tracker
```

Build and run (Windows PowerShell):

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out mlet.Main
```

Build and run (macOS / Linux):

```bash
javac -d out $(find src -name "*.java")
java -cp out mlet.Main
```

## Project Structure

```text
.
├── .github/          CI workflow, issue and pull request templates
├── data/             Datasets and their sources
├── docs/             Architecture and design documents
├── src/mlet/
│   ├── Main.java     Console menu (entry point)
│   ├── data/         Dataset and CSV loading
│   ├── model/        Model interface and algorithms
│   ├── tracker/      Experiment, metrics, tracker
│   ├── storage/      Saving and loading experiments
│   └── exception/    Custom exceptions
├── CONTRIBUTING.md
├── CHANGELOG.md
└── LICENSE
```

## Design

MLET is built around a `Model` interface, so the tracker can run any algorithm without knowing which one it is. New models can be added without changing the tracker. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the class diagram and data flow.

## Datasets

| Dataset | Samples | Features | Classes | License |
|---|---|---|---|---|
| Iris (Fisher, 1936) | 150 | 4 | 3 | CC BY 4.0 |
| Wine (Aeberhard & Forina, 1992) | 178 | 13 | 3 | CC BY 4.0 |

Both come from the UCI Machine Learning Repository. See [data/README.md](data/README.md).

## Roadmap

| Version | Goal | Status |
|---|---|---|
| v0.1 | Project setup, repository, starter classes | In progress |
| v0.2 | MVP: load Iris, run k-NN, save, list, compare | Planned |
| v1.0 | Naive Bayes, Wine, search, sort, export, tests | Planned |

## Contributing

Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## Team

| Name | Role |
|---|---|
| Kenenisa Tamena Abdisa | Team lead; experiment tracker and menu |
| Girma Damoz Garo | Dataset and CSV loader |
| Segni Seyoum Negasa | Models (k-NN, Naive Bayes) |
| Tarik Sisay Nigusse | Metrics and comparison |
| Yemsrach Mihret Mekuanint | Storage, exceptions, testing |

## License

Released under the [MIT License](LICENSE).

## Acknowledgements

Developed as the final project of CS 2010: Object-Oriented Programming (Fall 2026), Department of Electrical Engineering, Shaggar Institute of Technology, under the guidance of Dr. Jemal Bedaso.

Datasets: Fisher, R. A. (1936). *Iris*. UCI Machine Learning Repository. https://doi.org/10.24432/C56C76. Aeberhard, S., & Forina, M. (1992). *Wine*. UCI Machine Learning Repository. https://doi.org/10.24432/C5PC7J.