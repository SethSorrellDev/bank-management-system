import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * File:    BankConsole.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: The menu the bank operator sits in front of - every prompt,
 *          every message, and the loop that ties them to the model.
 *
 * <p>This is the only class that reads or prints, apart from the disk
 * warnings in {@link BankStorage}. {@link Bank} and {@link Account} return
 * values and throw exceptions; what the operator sees is decided here, in
 * one place, which is why the wording of every message could be matched to
 * the posted sample run without touching the model.</p>
 *
 * <p>Every read goes through {@link #readLine(String)} and is parsed by
 * hand rather than through {@code Scanner.nextInt()}. Mixing
 * {@code nextInt()} and {@code nextLine()} leaves the end-of-line marker
 * sitting in the buffer, so the next prompt for a customer name reads an
 * empty string and races past without stopping. Reading whole lines and
 * parsing them avoids that, and it also means a typo like "abc" where an
 * amount belongs becomes a reported {@link BankException} rather than an
 * uncaught crash.</p>
 *
 * <p>The bank and the scanner are both handed in rather than built here.
 * That is what lets {@link BankApp} load a saved bank before the console
 * ever runs, and what would let a test drive the menu from a fixed string
 * with no human typing.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class BankConsole {

    /** Returned by readChoice when the operator typed something unusable. */
    private static final int NOT_A_CHOICE = -1;

    /** Returned by readChoice when there is no more input to read. */
    private static final int END_OF_INPUT = -2;

    /** The bank this console is operating. */
    private final Bank bank;

    /** Where the operator's keystrokes come from. */
    private final Scanner scanner;

    /**
     * Opens a console over an existing bank.
     *
     * @param bank    the bank to operate, loaded or newly created
     * @param scanner where to read the operator's answers from
     */
    public BankConsole(Bank bank, Scanner scanner) {
        this.bank = bank;
        this.scanner = scanner;
    }

    /**
     * Shows the menu, does what was asked, and shows it again, until the
     * operator picks Exit.
     *
     * <p>The whole body of the loop is wrapped in one
     * {@code catch (BankException e)}. This is the payoff of giving every
     * bank error a common parent: several different things can go wrong
     * inside a single menu action, and the console handles them all
     * identically - print the message, redraw the menu, carry on. Nothing
     * the operator can type ends the program except choosing to end it.</p>
     */
    public void run() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readChoice();
            if (choice == END_OF_INPUT) {
                // Input ran out, which happens when the program is fed a
                // script rather than a person. Treat it as Exit rather than
                // looping forever on an empty read.
                return;
            }
            try {
                running = handleChoice(choice);
            } catch (BankException e) {
                reportFailure(e.getMessage());
            }
        }
    }

    /**
     * Carries out one menu selection.
     *
     * @param choice the number the operator picked
     * @return false when the operator chose to exit, true to keep going
     * @throws BankException if the action could not be completed
     */
    private boolean handleChoice(int choice) throws BankException {
        switch (choice) {
            case 1:
            case 2:
            case 3:
                createAccount(choice);
                break;
            case 4:
                deposit();
                break;
            case 5:
                withdraw();
                break;
            case 6:
                displayAccount();
                break;
            case 7:
                removeAccount();
                break;
            case 8:
                applyEndOfMonth();
                break;
            case 9:
                displayStatistics();
                break;
            case 10:
                return false;
            default:
                throw new BankException(
                        "Invalid choice! Please enter a number from 1 to 10.");
        }
        return true;
    }

    /**
     * Options 1, 2 and 3. The three differ only in which class gets built,
     * so the prompting is written once.
     *
     * @param type 1 for Checking, 2 for Gold, 3 for Regular
     * @throws BankException if the customer ID or account number is not a
     *                       whole number
     */
    private void createAccount(int type) throws BankException {
        System.out.println();
        String name = require(readLine("Please input the customer name: "));

        System.out.println();
        int customerId = parseInt(require(readLine("Please input the customer ID: ")),
                                  "customer ID");

        System.out.println();
        int number = parseInt(require(readLine("Please input the account number: ")),
                              "account number");

        Customer customer = new Customer(customerId, name);
        Account account;
        if (type == 1) {
            account = new CheckingAccount(number, customer);
        } else if (type == 2) {
            account = new GoldAccount(number, customer);
        } else {
            account = new RegularAccount(number, customer);
        }

        bank.addAccount(account);
        reportSuccess("Account created successfully!");
    }

    /**
     * Option 4.
     *
     * @throws BankException if the account is missing or the amount is unusable
     */
    private void deposit() throws BankException {
        int number = parseInt(require(readLine("Please input the account number: ")),
                              "account number");
        // Look the account up before asking for an amount, so a mistyped
        // account number is reported straight away rather than after the
        // operator has gone to the trouble of entering a figure. The sample
        // run shows exactly this: account 12 is rejected with no amount
        // prompt in between.
        bank.findAccount(number);

        BigDecimal amount = parseAmount(require(readLine("Please input the amount: ")));
        bank.deposit(number, amount);
        reportSuccess("Account updated successfully!");
    }

    /**
     * Option 5.
     *
     * <p>No account type refuses a withdrawal. Checking and Regular pay out
     * what they have; a Gold holder may withdraw indefinitely. So the only
     * things that can go wrong here are a missing account and an unusable
     * amount.</p>
     *
     * @throws BankException if the account is missing or the amount is unusable
     */
    private void withdraw() throws BankException {
        int number = parseInt(require(readLine("Please input the account number: ")),
                              "account number");
        bank.findAccount(number);

        BigDecimal amount = parseAmount(require(readLine("Please input the amount: ")));
        bank.withdraw(number, amount);
        reportSuccess("Account updated successfully!");
    }

    /**
     * Option 6.
     *
     * @throws BankException if the account is missing or the number is unusable
     */
    private void displayAccount() throws BankException {
        int number = parseInt(require(readLine("Please input the account number: ")),
                              "account number");
        reportSuccess(bank.findAccount(number).toString());
    }

    /**
     * Option 7.
     *
     * @throws BankException if the account is missing or the number is unusable
     */
    private void removeAccount() throws BankException {
        int number = parseInt(require(readLine("Please input the account number: ")),
                              "account number");
        bank.removeAccount(number);
        reportSuccess("Account removed successfully!");
    }

    /**
     * Option 8. One call, however many accounts of however many types.
     */
    private void applyEndOfMonth() {
        bank.applyEndOfMonth();
        reportSuccess("All accounts are updated successfully!");
    }

    /**
     * Option 9.
     */
    private void displayStatistics() {
        reportSuccess(bank.getStatistics().toString());
    }

    /**
     * Prints the menu and the prompt that follows it.
     */
    private void showMenu() {
        System.out.println();
        System.out.println("    Bank Menu");
        System.out.println(" =====================");
        System.out.println(" 1.  Create Checking Account");
        System.out.println(" 2.  Create Gold Account");
        System.out.println(" 3.  Create Regular Account");
        System.out.println(" 4.  Deposit");
        System.out.println(" 5.  Withdraw");
        System.out.println(" 6.  Display Account Info.");
        System.out.println(" 7.  Remove an Account");
        System.out.println(" 8.  Apply end of month (Interest/Fees)");
        System.out.println(" 9.  Display Bank Statistics");
        System.out.println(" 10. Exit");
        System.out.println();
        System.out.print("Please input your choice (1-10): ");
    }

    /**
     * Reads the operator's menu selection.
     *
     * <p>Returns a sentinel rather than throwing, because "that is not a
     * number" is not a banking error and does not belong in the
     * {@link BankException} family; {@link #handleChoice(int)} turns it
     * into the same "Invalid choice!" message as 0 or 99 would get.</p>
     *
     * @return the number typed, {@code NOT_A_CHOICE} if it was not a
     *         number, or {@code END_OF_INPUT} if there is nothing left to
     *         read
     */
    private int readChoice() {
        String line = readLine("");
        if (line == null) {
            return END_OF_INPUT;
        }
        try {
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            return NOT_A_CHOICE;
        }
    }

    /**
     * Prints a result the operator wanted, surrounded by blank lines so it
     * stands apart from the menu that follows.
     *
     * @param message what to say
     */
    private void reportSuccess(String message) {
        System.out.println();
        System.out.println(message);
        System.out.println();
    }

    /**
     * Prints a failure. Deliberately has no trailing blank line, which is
     * how the sample run spaces its "Account number not found!" message.
     *
     * @param message what went wrong
     */
    private void reportFailure(String message) {
        System.out.println();
        System.out.println(message);
    }

    /**
     * Shows a prompt and reads one whole line back.
     *
     * @param prompt what to show first; pass "" to read with no prompt
     * @return the line typed, or null when there is no more input
     */
    private String readLine(String prompt) {
        System.out.print(prompt);
        try {
            return scanner.nextLine();
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    /**
     * Turns a possibly-absent line into one we can use.
     *
     * @param line what {@link #readLine(String)} returned
     * @return the same line, trimmed
     * @throws BankException if the input ran out mid-question
     */
    private String require(String line) throws BankException {
        if (line == null) {
            throw new BankException("Input ended unexpectedly!");
        }
        return line.trim();
    }

    /**
     * Parses a whole number, turning a typo into something the console can
     * report instead of a crash.
     *
     * @param text  what the operator typed
     * @param label what the number was for, used in the message
     * @return the parsed value
     * @throws BankException if the text is not a whole number
     */
    private int parseInt(String text, String label) throws BankException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new BankException("Invalid " + label + ": \"" + text
                    + "\" is not a whole number.");
        }
    }

    /**
     * Parses a money amount.
     *
     * <p>Built from the operator's text directly rather than through a
     * {@code double}, so that what they typed is what is stored: going via
     * {@code double} would turn 0.10 into the nearest binary approximation
     * before BigDecimal ever saw it.</p>
     *
     * @param text what the operator typed
     * @return the parsed amount
     * @throws InvalidAmountException if the text is not a number
     */
    private BigDecimal parseAmount(String text) throws InvalidAmountException {
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException(
                    "Invalid amount: \"" + text + "\" is not a number.");
        }
    }
}
