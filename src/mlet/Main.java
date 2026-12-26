package mlet;

import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import mlet.data.CsvLoader;
import mlet.data.Dataset;
import mlet.exception.DatasetException;

/** Entry point of the MLET console application. */
public class Main {

    private static final Scanner INPUT = new Scanner(System.in);
    private static final String IRIS_DATASET_PATH = "data/iris.csv";

    public static void main(String[] args) {
        System.out.println("=== ML Experiment Tracker (MLET) ===");
        System.out.println("Project setup OK.");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1:
                    showDatasetDemo();
                    break;
                case 2:
                    System.out.println("No experiments yet. (Coming soon)");
                    break;
                case 3:
                    showAbout();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please enter 0, 1, 2 or 3.");
            }
        }
        System.out.println("Goodbye!");
    }

    /** Prints the main menu. */
    private static void printMenu() {
        System.out.println();
        System.out.println("--- Main Menu ---");
        System.out.println("1. Dataset demo");
        System.out.println("2. List experiments");
        System.out.println("3. About");
        System.out.println("0. Exit");
    }

    /**
     * Asks for a whole number and keeps asking until the user types one.
     *
     * @param prompt the text shown to the user
     * @return the number entered
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = INPUT.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    /** Loads the Iris dataset from CSV and prints its summary and class distribution. */
    private static void showDatasetDemo() {
        try {
            Dataset iris = CsvLoader.load(IRIS_DATASET_PATH);
            System.out.println(
                    "Loaded dataset: " + iris.getName() + " (" + IRIS_DATASET_PATH + ")");
            System.out.println("Samples: " + iris.size());
            System.out.println("Features: " + iris.getFeatureCount());

            Map<String, Integer> distribution = new TreeMap<>();
            for (String label : iris.getLabels()) {
                distribution.merge(label, 1, Integer::sum);
            }
            System.out.println("Class distribution:");
            for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue());
            }
        } catch (DatasetException e) {
            System.out.println("Could not load dataset: " + e.getMessage());
        }
    }

    /** Prints a short description of the project. */
    private static void showAbout() {
        System.out.println("MLET records, runs, and compares machine learning experiments.");
        System.out.println("Version 0.1 (project setup)");
    }
}
