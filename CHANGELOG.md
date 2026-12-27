# Changelog

## [Unreleased]

### Added
- Project structure, documentation, and CI build check.
- `Dataset` and `CsvLoader` with the Iris and Wine datasets.
- `Model` interface, `BaseModel`, k-NN and Gaussian Naive Bayes models.
- `Experiment`, `ExperimentTracker` and `Metrics` (accuracy, macro precision, recall, F1-score, confusion matrix).
- File storage of experiments in `data/experiments.txt`.
- Saved experiments keep their confusion matrix, and old records still load.
- Custom exceptions for bad dataset files, wrong settings and unknown experiment IDs.
- Tests in `test/mlet/MletTest.java`.
- Console menu: run, list, compare, search, sort, and export to CSV.

### Changed
- Experiments are printed as readable blocks, and the comparison table shows more fields.
- Team now commits directly to `main`.

### Fixed
- The program exits cleanly when console input ends.
- README badge and clone links.
