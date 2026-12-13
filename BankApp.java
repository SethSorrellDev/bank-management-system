import java.util.Scanner;

/**
 * File:    BankApp.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: Entry point. Loads any saved bank, hands it to the console,
 *          and saves it again when the operator is done.
 *
 * <p>Deliberately tiny. Keeping {@code main} in a class of its own, rather
 * than on {@link BankConsole} or {@link Bank}, means the program's
 * start-up sequence - load, run, save - is visible in one short method
 * instead of buried among menu handling. It also keeps
 * {@link BankConsole} free of any knowledge that saving exists, so the
 * console could be reused in a version of the program that does not
 * persist anything at all.</p>
 *
 * <p>To run the system from a clean slate - for instance to reproduce the
 * posted sample run exactly - delete the save file first. Its name is
 * reported by {@link BankStorage#getFileName()} and is {@code bank.dat} in
 * the working directory.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class BankApp {

    /**
     * Not meant to be instantiated; this class only holds {@code main}.
     */
    private BankApp() {
    }

    /**
     * Starts the banking system.
     *
     * <p>The save happens after {@link BankConsole#run()} returns, which
     * covers both ways a session can end: the operator choosing Exit, and
     * the input running out when the program is fed a script.</p>
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Bank bank = BankStorage.load();
        Scanner scanner = new Scanner(System.in);

        new BankConsole(bank, scanner).run();

        BankStorage.save(bank);
        scanner.close();
    }
}
