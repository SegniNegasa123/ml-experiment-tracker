# Architecture

MLET follows a simple layered design: data, models, tracking, storage, and two interfaces: a window and a console menu.

```mermaid
classDiagram
    class Model {
        <<interface>>
        +getName() String
        +train(Dataset) void
        +predict(double[]) String
        +getParameters() Map
    }
    class BaseModel {
        <<abstract>>
    }
    class KNNModel
    class NaiveBayesModel
    class Dataset
    class Metrics
    class Experiment
    class ExperimentTracker
    class CsvLoader
    class ExperimentStorage {
        <<interface>>
        +save(List) void
        +load() List
    }
    class FileExperimentStorage
    class App
    class Main

    Model <|.. BaseModel
    BaseModel <|-- KNNModel
    BaseModel <|-- NaiveBayesModel
    Model ..> Dataset
    CsvLoader ..> Dataset
    ExperimentStorage <|.. FileExperimentStorage
    Experiment --> Metrics
    ExperimentTracker "1" o-- "*" Experiment
    ExperimentTracker ..> Model
    ExperimentTracker --> ExperimentStorage
    App --> ExperimentTracker
    Main --> ExperimentTracker
```

## Data flow

1. The user loads a CSV file into a `Dataset`.
2. The `Dataset` is shuffled with the seed and split into training and test parts.
3. A `Model` is trained on the training part and predicts the test part.
4. `Metrics` compares predictions with the true labels.
5. An `Experiment` stores the settings and metrics, and `ExperimentTracker` keeps it in a list.
6. `ExperimentStorage` saves the list to a file so it survives restarts.

## How the metrics are calculated

`Metrics.evaluate(actual, predicted)` first builds a confusion matrix. Rows are the
actual classes and columns are the predicted classes. Every other score comes from it.

| Metric | Formula | Meaning |
|---|---|---|
| Accuracy | correct / total | How many of all predictions were right |
| Precision | TP / (TP + FP) | When the model says a class, how often it is right |
| Recall | TP / (TP + FN) | How many samples of a class the model found |
| F1-score | 2PR / (P + R) | One number that balances precision and recall |

TP = true positives, FP = false positives, FN = false negatives.

Precision, recall and F1-score are macro averages: they are calculated for each class
and then averaged, so every class counts equally. If a denominator is 0, the score is 0.

Example (Iris, k-NN, k = 5, split 0.8, seed 42): 28 of 30 predictions are correct, so
accuracy is 0.9333. The precision per class is 1.00, 0.90 and 0.923, so the macro
precision is 0.9410.

## OOP concepts used

| Concept | Where |
|---|---|
| Abstraction | `Model` and `ExperimentStorage` interfaces |
| Inheritance | `BaseModel` and its subclasses, `DatasetFormatException` extends `DatasetException` |
| Polymorphism | The tracker calls any `Model` the same way |
| Encapsulation | Private fields with getters in `Dataset`, `Experiment`, `Metrics` |
| Collections | `ArrayList` in the tracker, `TreeMap` in Naive Bayes, `HashMap` in storage |
| Sorting | `Experiment` is `Comparable` by time, and `Comparator` sorts by other values |
| Exception handling | Custom exceptions for bad input and missing files |
| File handling | `FileExperimentStorage`, `CsvLoader`, CSV export |

## Design decisions

- **No external libraries:** keeps the project easy to build and every algorithm easy to explain.
- **Two interfaces, one core:** the window and the console menu use the same tracker, models and
  storage, so they always give the same results.
- **Plain text storage:** simple to inspect, debug, and demonstrate.
- **Small datasets:** training takes a few milliseconds or less, so demos are fast and reliable.
