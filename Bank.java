import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.LinkedHashMap;

/**
 * File:    Bank.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: The bank itself - the collection of accounts, and every
 *          operation that needs to see more than one account at a time.
 *
 * <p>A Bank <em>uses</em> its accounts. It is not a kind of account, and an
 * account is not a kind of bank, so this is not inheritance. The UML draws it
 * as a "uses" arrow rather than an aggregation diamond, as recommended when
 * the design was reviewed. The accounts are held in a map whose values are
 * declared as the supertype, which is what lets one loop apply the end of the
 * month to a Checking, a Gold, and a Regular account in turn without ever
 * asking which is which.</p>
 *
 * <p>A {@link LinkedHashMap} rather than a plain HashMap or a list. The
 * hashing gives constant-time lookup by account number, which is what every
 * menu option does first; the "linked" part preserves the order accounts
 * were opened in, which the statistics rely on - when two accounts are tied
 * for the largest balance the sample run expects the one opened first.</p>
 *
 * <p>Nothing in here prints. Every method either returns a value or throws,
 * and {@link BankConsole} decides what the operator sees. Keeping the
 * console out of the model is what lets the same Bank class sit behind a
 * test harness, or a window, without being rewritten.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class Bank implements Serializable {

    /** Version marker so saved files stay readable as the class evolves. */
    private static final long serialVersionUID = 1L;

    /** Every account this bank holds, keyed by number, in opening order. */
    private final LinkedHashMap<Integer, Account> accounts;

    /**
     * Opens a bank with no accounts.
     */
    public Bank() {
        this.accounts = new LinkedHashMap<>();
    }

    /**
     * Files a new account.
     *
     * <p>Does not check that the account number is unused. That is
     * deliberate: the specification's simplifying assumptions say the
     * uniqueness of account numbers and customer IDs is not accounted for,
     * so rejecting a repeat would be stricter than the system is asked to
     * be. Because the accounts live in a map keyed by number, opening a
     * second account under an existing number replaces the first.</p>
     *
     * @param account the account to add
     */
    public void addAccount(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    /**
     * Looks up one account.
     *
     * <p>Throws rather than returning null. A null return would let a
     * caller forget to check and get a NullPointerException several lines
     * later, pointing at the wrong place entirely; a checked exception makes
     * the compiler insist the caller deals with it here.</p>
     *
     * @param number the account number to look for
     * @return the matching account
     * @throws AccountNotFoundException if no account has that number
     */
    public Account findAccount(int number) throws AccountNotFoundException {
        Account account = accounts.get(number);
        if (account == null) {
            throw new AccountNotFoundException(number);
        }
        return account;
    }

    /**
     * Closes an account.
     *
     * @param number the account number to remove
     * @throws AccountNotFoundException if no account has that number
     */
    public void removeAccount(int number) throws AccountNotFoundException {
        if (accounts.remove(number) == null) {
            throw new AccountNotFoundException(number);
        }
    }

    /**
     * Puts money into one account.
     *
     * @param number the account to pay into
     * @param amt    how much, greater than zero
     * @throws AccountNotFoundException if no account has that number
     * @throws InvalidAmountException   if the amount is zero or negative
     */
    public void deposit(int number, BigDecimal amt)
            throws AccountNotFoundException, InvalidAmountException {
        findAccount(number).deposit(amt);
    }

    /**
     * Takes money out of one account. Which rule applies depends on the
     * kind of account, and this method does not need to know which.
     *
     * @param number the account to pay out of
     * @param amt    how much, greater than zero
     * @return the amount actually withdrawn, which may be less than asked
     * @throws AccountNotFoundException if no account has that number
     * @throws InvalidAmountException   if the amount is zero or negative
     */
    public BigDecimal withdraw(int number, BigDecimal amt)
            throws AccountNotFoundException, InvalidAmountException {
        return findAccount(number).withdraw(amt);
    }

    /**
     * Runs the end of the month across every account.
     *
     * <p>This is the method the whole inheritance hierarchy was built for.
     * Three lines, no switch, no instanceof, and adding a fourth account
     * type later would change nothing here.</p>
     */
    public void applyEndOfMonth() {
        for (Account account : accounts.values()) {
            account.applyEndOfMonth();
        }
    }

    /**
     * Counts the open accounts.
     *
     * @return how many accounts the bank holds
     */
    public int getAccountCount() {
        return accounts.size();
    }

    /**
     * Gathers the figures for menu option 9.
     *
     * <p>One pass over the accounts collects all four, so they are
     * guaranteed to describe the same moment.</p>
     *
     * <p>The average is computed with sixteen significant digits rather
     * than rounded to the cent, because that is what the expected output
     * shows: 200.00 across three accounts prints as 66.66666666666667. A
     * plain BigDecimal division would throw instead, since one third does
     * not terminate in decimal and BigDecimal refuses to guess a precision.
     * An empty bank averages zero rather than dividing by zero.</p>
     *
     * <p>The largest-balance comparison is strictly greater than, so a tie
     * leaves the earlier account in place. That matters: in the sample run
     * the Gold and Regular accounts are level at $100.00 when the
     * statistics are first printed, and the expected output names the Gold
     * holder, who was opened first.</p>
     *
     * @return a snapshot of the bank's figures
     */
    public BankStatistics getStatistics() {
        BigDecimal total = BigDecimal.ZERO;
        int zeroCount = 0;
        Account largest = null;

        for (Account account : accounts.values()) {
            BigDecimal balance = account.getBalance();
            total = total.add(balance);
            if (balance.compareTo(BigDecimal.ZERO) == 0) {
                zeroCount++;
            }
            if (largest == null || balance.compareTo(largest.getBalance()) > 0) {
                largest = account;
            }
        }

        BigDecimal average = accounts.isEmpty()
                ? BigDecimal.ZERO
                : total.divide(new BigDecimal(accounts.size()), MathContext.DECIMAL64);
        String largestOwner = (largest == null) ? "N/A" : largest.getCustomer().getName();

        return new BankStatistics(total, average, zeroCount, largestOwner);
    }
}
