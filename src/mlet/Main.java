package mlet;

import java.util.Scanner;
import mlet.data.Dataset;

/** Entry point of the MLET console application. */
public class Main {

    private static final Scanner INPUT = new Scanner(System.in);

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

    /** Builds a tiny dataset in code to show that the Dataset class works. */
    private static void showDatasetDemo() {
        double[][] features = {
                { 5.1, 3.5, 1.4, 0.2 },
                { 7.0, 3.2, 4.7, 1.4 },
                { 6.3, 3.3, 6.0, 2.5 }
        };
        String[] labels = { "setosa", "versicolor", "virginica" };

        Dataset demo = new Dataset(features, labels);
        System.out.println("Dataset created with " + demo.size() + " samples.");
        for (int i = 0; i < demo.size(); i++) {
            System.out.println("Sample " + (i + 1) + ": label = " + demo.getLabels()[i]
                    + ", first feature = " + demo.getFeatures()[i][0]);
        }
    }

    /** Prints a short description of the project. */
    private static void showAbout() {
        System.out.println("MLET records, runs, and compares machine learning experiments.");
        System.out.println("Version 0.1 (project setup)");
    }
}