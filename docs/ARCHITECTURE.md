# Architecture

MLET follows a simple layered design: data, models, tracking, storage, and a console interface.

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
    class ExperimentStorage

    Model <|.. BaseModel
    BaseModel <|-- KNNModel
    BaseModel <|-- NaiveBayesModel
    Model ..> Dataset
    Experiment --> Metrics
    ExperimentTracker "1" o-- "*" Experiment
    ExperimentTracker ..> Model
    ExperimentTracker --> ExperimentStorage
```

## Data flow

1. The user loads a CSV file into a `Dataset`.
2. The `Dataset` is split into training and test parts.
3. A `Model` is trained on the training part and predicts the test part.
4. `Metrics` compares predictions with the true labels.
5. An `Experiment` stores the settings and metrics, and `ExperimentTracker` keeps it in a list.
6. `ExperimentStorage` saves the list to a file so it survives restarts.

## OOP concepts used

| Concept | Where |
|---|---|
| Abstraction | `Model` interface |
| Inheritance | `BaseModel` and its subclasses |
| Polymorphism | The tracker calls any `Model` the same way |
| Encapsulation | Private fields with getters in `Dataset`, `Experiment`, `Metrics` |
| Collections | `ArrayList`, `HashMap` in the tracker |
| Exception handling | Custom exceptions for bad input and missing files |
| File handling | `ExperimentStorage`, CSV loading |

## Design decisions

- **No external libraries:** keeps the project easy to build and every algorithm easy to explain.
- **Plain text storage:** simple to inspect, debug, and demonstrate.
- **Small datasets:** training takes milliseconds, so demos are fast and reliable.