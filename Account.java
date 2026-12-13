import java.io.Serializable;
import java.math.BigDecimal;

/**
 * File:    Account.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: Abstract superclass holding everything the three account types
 *          share, and declaring the one operation each type answers
 *          differently.
 *
 * <p>Abstract on purpose. There is no such thing as "an account" on the
 * menu - the operator always picks Checking, Gold, or Regular - so letting
 * somebody write {@code new Account(...)} would create a thing the bank has
 * no rules for. The compiler should stop that.</p>
 *
 * <p>The specification names account number, balance, and customer
 * information as common to all three, so those are the three fields here.
 * The single abstract method is {@link #applyEndOfMonth()}, because the end
 * of the month is where the types genuinely disagree and that disagreement
 * is the reason the subclasses exist at all.</p>
 *
 * <p>Money is {@link BigDecimal} rather than {@code double}. A balance is
 * an exact quantity of cents, and binary floating point cannot hold values
 * like 0.1 exactly, so repeated interest and fees on a {@code double} drift
 * away from the true figure. BigDecimal also makes the rounding policy
 * explicit at each step instead of leaving it to the hardware.</p>
 *
 * <p>Serializable so that {@link BankStorage} can write whole accounts to
 * disk between runs.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public abstract class Account implements Serializable {

    /** Version marker so saved files stay readable as the class evolves. */
    private static final long serialVersionUID = 1L;

    /** The number the operator uses to find this account. Never changes. */
    protected int accountNumber;

    /** Current balance in dollars. */
    protected BigDecimal balance;

    /** Who owns this account. Aggregation, not inheritance - see Customer. */
    protected Customer customer;

    /**
     * Opens an account at a zero balance.
     *
     * <p>New accounts always open empty. The sample run confirms this: an
     * account is created, then funded by a separate deposit.</p>
     *
     * <p>The balance is built with the string "0.00" rather than the number
     * 0.0, so it starts at a scale of two decimal places and stays there
     * through the arithmetic below.</p>
     *
     * @param number   the number this account is filed under
     * @param customer the person who owns it
     */
    public Account(int number, Customer customer) {
        this.accountNumber = number;
        this.customer = customer;
        this.balance = new BigDecimal("0.00");
    }

    /**
     * Adds money to the account.
     *
     * <p>Rejects zero and negative amounts. A negative deposit would be a
     * withdrawal wearing a disguise, and would slip past the withdrawal
     * rule below, so it is refused here rather than quietly honoured.</p>
     *
     * @param amount how much to add, greater than zero
     * @throws InvalidAmountException if the amount is zero or negative
     */
    public void deposit(BigDecimal amount) throws InvalidAmountException {
        requirePositive(amount);
        balance = balance.add(amount);
    }

    /**
     * Takes money out of the account and reports how much actually left it.
     *
     * <p>This is the rule the specification gives for Checking and Regular:
     * when the amount asked for is more than the balance, only the money
     * actually there is withdrawn. Nothing is refused and nothing is driven
     * negative. The sample run exercises it - $150.00 is withdrawn from a
     * $50.00 checking balance, the operation reports success, and the
     * account is afterwards shown at $0.00 and counted among the empty
     * accounts.</p>
     *
     * <p>Returning the amount actually paid out, rather than nothing, is
     * what lets a caller tell a full withdrawal from a partial one without
     * reading the balance before and after and working it out by
     * subtraction.</p>
     *
     * <p>{@link GoldAccount} overrides this, because a Gold holder may
     * withdraw indefinitely.</p>
     *
     * @param amount how much to take out, greater than zero
     * @return the amount actually withdrawn, which may be less than asked
     * @throws InvalidAmountException if the amount is zero or negative
     */
    public BigDecimal withdraw(BigDecimal amount) throws InvalidAmountException {
        requirePositive(amount);
        // max(ZERO) guards the case where a monthly fee has already pushed
        // the balance below zero: there is nothing to pay out, so pay out
        // nothing rather than letting a negative balance climb toward zero.
        BigDecimal available = balance.max(BigDecimal.ZERO);
        BigDecimal actual = amount.min(available);
        balance = balance.subtract(actual);
        return actual;
    }

    /**
     * Applies this account type's monthly interest and fees.
     *
     * <p>Abstract because this is where the three types actually disagree.
     * Checking is charged for its extra transactions, Gold earns 5%, and
     * Regular earns 6% and is then charged a maintenance fee. Declaring it
     * here is what lets {@link Bank#applyEndOfMonth()} be a single loop with
     * no {@code switch} and no {@code instanceof}.</p>
     */
    public abstract void applyEndOfMonth();

    /**
     * Names this kind of account.
     *
     * @return a human-readable label for this account type
     */
    public abstract String getAccountType();

    /**
     * Gives the number the operator uses to find this account.
     *
     * @return the number this account is filed under
     */
    public int getAccountNumber() {
        return accountNumber;
    }

    /**
     * Reads the balance without changing it.
     *
     * @return the current balance in dollars
     */
    public BigDecimal getBalance() {
        return balance;
    }

    /**
     * Gives the account holder.
     *
     * @return the person who owns this account
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Refuses an amount that is missing, zero, or negative.
     *
     * <p>Shared by {@link #deposit(BigDecimal)} and
     * {@link #withdraw(BigDecimal)} here and in the subclasses, so the rule
     * is written once.</p>
     *
     * @param amount the amount to check
     * @throws InvalidAmountException if the amount cannot be used
     */
    protected void requirePositive(BigDecimal amount) throws InvalidAmountException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(
                    "Invalid amount: " + amount + ". Amount must be greater than zero.");
        }
    }

    /**
     * The details block printed by menu option 6.
     *
     * <p>The balance is printed through {@code doubleValue()} rather than
     * BigDecimal's own {@code toString()}. BigDecimal keeps its scale, so a
     * balance of "0.00" would print as 0.00, where the expected output in
     * the sample run reads 0.0.</p>
     *
     * @return the account's details, formatted as in the sample run
     */
    @Override
    public String toString() {
        String nl = System.lineSeparator();
        return "Details of account# " + accountNumber + " :" + nl
             + "--------------------------" + nl
             + "Customer Id:  " + customer.getCustomerId() + nl
             + "Customer Name:" + customer.getName() + nl
             + "Balance:      " + balance.doubleValue();
    }
}
