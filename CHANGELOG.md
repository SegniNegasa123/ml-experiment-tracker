# Changelog

## [1.0.0] - 2026-12-27

### Added
- Project structure, documentation, and CI build check.
- `Dataset` and `CsvLoader` with the Iris and Wine datasets.
- `Model` interface, `BaseModel`, k-NN and Gaussian Naive Bayes models.
- `Experiment`, `ExperimentTracker` and `Metrics` (accuracy, macro precision, recall, F1-score, confusion matrix).
- File storage of experiments in `data/experiments.txt`.
- Saved experiments keep their confusion matrix, and old records still load.
- Custom exceptions for bad dataset files, wrong settings and unknown experiment IDs.
- Tests in `test/mlet/MletTest.java`.
- A window (`mlet.gui.App`) to run, compare, search, sort and export, opened with `MLET.bat` on Windows.
- Console menu: run, list, compare, search, sort, and export to CSV.

### Changed
- Experiments are printed as readable blocks, and the comparison says which F1-score is better.
- Dates are shown in the time zone of the computer.
- The tracker uses `Dataset.split`, so the splitting code exists only once.
- Team now commits directly to `main`.

### Fixed
- The program exits cleanly when console input ends.
- The split ratio must be from 0.1 to 0.9, and k cannot be larger than the training set.
- CSV export can no longer overwrite the files in the `data` folder.
- Clear messages for a missing dataset file and a damaged experiments file.
- README badge and clone links.
