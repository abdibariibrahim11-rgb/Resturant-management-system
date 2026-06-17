package ui;

import java.util.Scanner;

/**
 * Validates user input for the command line application.
 * This class ensures that numeric choices and text input
 * are entered in a valid format.
 *
 */
public class InputValidator {

    private Scanner scanner;

    /**
     * Constructs an InputValidator object and initializes the scanner.
     */
    public InputValidator() {
        scanner = new Scanner(System.in);
    }

    /**
     * Prompts the user for an integer value.
     * Repeats until a valid integer is entered.
     *
     * @param prompt the message shown to the user
     * @return a valid integer entered by the user
     */
    public int getIntInput(String prompt) {
        int value;

        while (true) {
            System.out.print(prompt);

            if (scanner.hasNextInt()) {
                value = scanner.nextInt();
                scanner.nextLine();
                return value;
            } else {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    /**
     * Prompts the user for a double value.
     * Repeats until a valid double is entered.
     *
     * @param prompt the message shown to the user
     * @return a valid double entered by the user
     */
    public double getDoubleInput(String prompt) {
        double value;

        while (true) {
            System.out.print(prompt);

            if (scanner.hasNextDouble()) {
                value = scanner.nextDouble();
                scanner.nextLine();
                return value;
            } else {
                System.out.println("Invalid input. Please enter a valid number.");
                scanner.nextLine();
            }
        }
    }

    /**
     * Prompts the user for a string value.
     * Repeats until a non-empty string is entered.
     *
     * @param prompt the message shown to the user
     * @return the user's input as a non-empty string
     */
    public String getStringInput(String prompt) {
        String input;

        while (true) {
            System.out.print(prompt);
            input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            } else {
                System.out.println("Input cannot be empty. Please try again.");
            }
        }
    }

    /**
     * Prompts the user for a menu choice within a valid range.
     * Repeats until the entered value is between min and max.
     *
     * @param min the minimum valid value
     * @param max the maximum valid value
     * @return a validated menu choice
     */
    public int getValidatedChoice(int min, int max) {
        int choice;

        while (true) {
            choice = getIntInput("Enter choice (" + min + "-" + max + "): ");

            if (choice >= min && choice <= max) {
                return choice;
            } else {
                System.out.println("Invalid choice. Please enter a value between " + min + " and " + max + ".");
            }
        }
    }

    /**
     * Prompts the user for a yes or no confirmation.
     *
     * @param prompt the message shown to the user
     * @return true if the user enters 'y' or 'Y', false otherwise
     */
    public boolean getYesNoInput(String prompt) {
        System.out.print(prompt + " (y/n): ");
        String input = scanner.nextLine().trim().toLowerCase();
        return input.equals("y") || input.equals("yes");
    }

    /**
     * Closes the scanner resource.
     * Should be called when the application shuts down.
     */
    public void close() {
        if (scanner != null) {
            scanner.close();
        }
    }
}