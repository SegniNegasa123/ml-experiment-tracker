# MLET: Machine Learning Experiment Tracker

![Build](https://github.com/SegniNegasa123/ml-experiment-tracker/actions/workflows/build.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange)

A lightweight Java application for recording, running, and comparing machine learning experiments. It uses no external libraries.

## Overview

When people train machine learning models, they try many settings and usually lose track of which one worked best. MLET keeps every experiment in one organized place. It can also run small experiments itself, so every saved result is real, reproducible, and easy to compare.

## Features

- [x] Load datasets from CSV files (Iris, Wine)
- [x] Train and evaluate models: k-Nearest Neighbors, Gaussian Naive Bayes
- [x] Record each experiment: model, parameters, data split, metrics, training time, notes
- [x] Metrics: accuracy, macro precision, recall, F1-score, confusion matrix
- [x] Search by model or dataset, sort by metric, compare experiments side by side
- [x] Persistent storage in a plain text file
- [x] Export a summary report as CSV
- [x] A window to run, compare, sort and export experiments, and a console menu that can also search and save notes

![The MLET window](docs/window.png)

## Example session in the console

```text
Choose an option: 1
Choose dataset: 1
Choose model: 1
Enter k (number of neighbors): 5
Enter training split ratio (0.1 - 0.9): 0.8
Enter random seed: 42
Enter experiment notes (optional): First test

Experiment #1  (2026-12-27 23:11:50)
  Dataset:       iris
  Model:         k-NN (k=5)
  Split / seed:  0.8 / 42
  Accuracy:      0.9333
  Correct:       28 of 30
  Precision:     0.9410
  Recall:        0.9410
  F1-score:      0.9410
  Training time: less than 1 ms
  Notes:         First test

Confusion matrix (rows = actual, columns = predicted)
                       Iris-setosa  Iris-versicolor   Iris-virginica
      Iris-setosa                7                0                0
  Iris-versicolor                0                9                1
   Iris-virginica                0                1               12
```

## Getting Started

**Requirements:** JDK 17 or newer, Git.

```bash
git clone https://github.com/SegniNegasa123/ml-experiment-tracker.git
cd ml-experiment-tracker
```

**Open the window (Windows):** double-click `MLET.bat`. It builds the project and opens the app.

**Open the window (macOS / Linux):**

```bash
javac -d out $(find src -name "*.java")
java -cp out mlet.gui.App
```

**Use the console menu instead (Windows PowerShell):**

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out mlet.Main
```

**Use the console menu instead (macOS / Linux):**

```bash
javac -d out $(find src -name "*.java")
java -cp out mlet.Main
```

Run both from the project root folder. They read `data/iris.csv` and `data/wine.csv` by that relative path, and share the saved experiments in `data/experiments.txt`.

## Running the tests

The tests are plain Java and need no library. Build the project first, then run (Windows, macOS, Linux):

```bash
javac -cp out -d out test/mlet/MletTest.java
java -cp out mlet.MletTest
```

## Project Structure

```text
.
├── .github/          CI workflow and issue templates
├── data/             Datasets and their sources
├── docs/             Architecture and design documents
├── src/mlet/
│   ├── Main.java     Console menu
│   ├── gui/          The window (App.java is the entry point)
│   ├── data/         Dataset and CSV loading
│   ├── model/        Model interface and algorithms
│   ├── tracker/      Experiment, metrics, tracker
│   ├── storage/      Saving and loading experiments
│   └── exception/    Custom exceptions
├── test/mlet/        Tests for metrics, CSV loading, storage and tracker
├── MLET.bat          Opens the window on Windows
├── CONTRIBUTING.md
└── CHANGELOG.md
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
| v0.1 | Project setup, repository, starter classes | Done |
| v0.2 | MVP: load Iris, run k-NN, save, list, compare | Done |
| v1.0 | Full metrics (precision, recall, F1, confusion matrix), unit tests, final polish | Done |

## Contributing

Please read [CONTRIBUTING.md](CONTRIBUTING.md) before you commit.

## Team

| Name | Role |
|---|---|
| Kenenisa Tamena Abdisa | Team lead; experiment tracker and menu |
| Girma Damoz Garo | Dataset and CSV loader |
| Segni Seyoum Negasa | Models (k-NN, Naive Bayes) |
| Tarik Sisay Nigusse | Metrics and comparison |
| Yemsrach Mihret Mekuanint | Storage, exceptions, testing |

## Acknowledgements

Datasets: Fisher, R. A. (1936). *Iris*. UCI Machine Learning Repository. https://doi.org/10.24432/C56C76. Aeberhard, S., & Forina, M. (1992). *Wine*. UCI Machine Learning Repository. https://doi.org/10.24432/C5PC7J.
