import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * File:    BankStorage.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: Long-term retention of the bank between program runs, using
 *          Java's object serialization. This is the optional extra credit
 *          described in the project specification.
 *
 * <p>Serialization was chosen over JDBC because the whole state of the
 * system is one {@link Bank} object that already owns everything beneath
 * it. Writing that single object writes every account and every customer
 * with it, in one call, with no schema to design and no driver to install
 * - and reading it back rebuilds the exact object graph, including which
 * subclass each account was. A relational database would mean flattening
 * three account types into tables and reassembling them on load, which is
 * a great deal of work to store what is, here, one object.</p>
 *
 * <p>This class is the one deliberate exception to the rule that only
 * {@link BankConsole} prints. A disk failure is not something the menu
 * asked for and has no sensible return value, so it is reported where it
 * happens and the program carries on rather than losing the session.</p>
 *
 * <p>Everything stored must implement {@code Serializable}: {@link Bank},
 * {@link Account} and its three subclasses, and {@link Customer} all do.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class BankStorage {

    /** Where the bank is kept between runs, in the working directory. */
    private static final String FILE_NAME = "bank.dat";

    /**
     * Not meant to be instantiated; both operations are static.
     */
    private BankStorage() {
    }

    /**
     * Writes the whole bank to disk, replacing any previous save.
     *
     * <p>One {@code writeObject} call stores the bank, its map of
     * accounts, every account's balance and transaction count, and every
     * customer, because they all hang off the one object.</p>
     *
     * @param bank the bank to store
     */
    public static void save(Bank bank) {
        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(bank);
        } catch (IOException e) {
            System.out.println();
            System.out.println("Warning: could not save the bank (" + e.getMessage()
                    + "). This session's changes will be lost.");
        }
    }

    /**
     * Reads the bank back from disk.
     *
     * <p>A missing file is the normal first run, not an error, so it
     * quietly produces a new empty bank. A file that exists but cannot be
     * read is a real problem and is reported, but still produces an empty
     * bank rather than stopping the program - the operator can always
     * rebuild the accounts, and refusing to start would help nobody.</p>
     *
     * @return the stored bank, or a new empty one when there is nothing to
     *         read
     */
    public static Bank load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return new Bank();
        }
        try (ObjectInputStream in =
                     new ObjectInputStream(new FileInputStream(file))) {
            return (Bank) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Warning: could not read " + FILE_NAME + " ("
                    + e.getMessage() + "). Starting with an empty bank.");
            return new Bank();
        }
    }

    /**
     * Reports where the bank is stored, so the README and any test can
     * name the file without repeating the string.
     *
     * @return the save file's name
     */
    public static String getFileName() {
        return FILE_NAME;
    }
}
