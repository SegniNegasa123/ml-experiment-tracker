# Datasets

| File | Source | Samples | Features | License |
|---|---|---|---|---|
| `iris.csv` | https://doi.org/10.24432/C56C76 | 150 | 4 | CC BY 4.0 |
| `wine.csv` | https://doi.org/10.24432/C5PC7J | 178 | 13 | CC BY 4.0 |

## Format

Comma-separated values (UTF-8, LF line endings), **with a header row** naming each column. Numeric feature columns come first and the class label is the last column (`label`).

- `iris.csv`: 150 data rows (plus 1 header row), 4 numeric features, class labels `Iris-setosa` (50), `Iris-versicolor` (50), and `Iris-virginica` (50).
- `wine.csv`: 178 data rows (plus 1 header row), 13 numeric features, class labels `1` (59), `2` (71), and `3` (48). Note that the original UCI Wine file places the class label in the **first** column; it was moved to the last column here to match the documented format.

Attribution: Fisher, R. A. (1936). *Iris*. Aeberhard, S., & Forina, M. (1992). *Wine*. Both from the UCI Machine Learning Repository.
