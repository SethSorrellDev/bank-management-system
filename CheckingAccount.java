import java.math.BigDecimal;

/**
 * File:    CheckingAccount.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: A day-to-day account. Earns no interest, and is charged a flat
 *          fee for every transaction past the first two in a month.
 *
 * <p>This is the only account type that counts its transactions, because
 * it is the only one the specification charges for them. The count covers
 * both deposits and withdrawals, which is why this class overrides both
 * operations, and it is reset by {@link #applyEndOfMonth()} - the two free
 * transactions are two per month, not two for the life of the account.</p>
 *
 * <p>The fee is taken at the end of the month rather than as each
 * transaction happens. The sample run settles this: after three
 * transactions the account is displayed at exactly $0.00, which it could
 * not be if the third transaction had already cost it $3.00.</p>
 *
 * <p>Keeps the withdrawal rule inherited from {@link Account}: ask for
 * more than is there and only what is there is paid out.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class CheckingAccount extends Account {

    /** Version marker so saved files stay readable as the class evolves. */
    private static final long serialVersionUID = 1L;

    /** How many transactions a month cost nothing. */
    private static final int FREE_LIMIT = 2;

    /** What each transaction past the free ones costs, in dollars. */
    private static final BigDecimal FEE = new BigDecimal("3.00");

    /** Deposits and withdrawals so far this month. */
    private int transactionCount;

    /**
     * Opens an empty checking account with no transactions yet recorded.
     *
     * @param number   the number this account is filed under
     * @param customer the person who owns it
     */
    public CheckingAccount(int number, Customer customer) {
        super(number, customer);
        this.transactionCount = 0;
    }

    /**
     * Adds money and counts the deposit against this month's allowance.
     *
     * <p>Calls the superclass first on purpose. If the amount is refused,
     * the exception propagates and the count is never touched - a rejected
     * deposit is not a transaction and must not cost the customer $3.00.</p>
     *
     * @param amount how much to add, greater than zero
     * @throws InvalidAmountException if the amount is zero or negative
     */
    @Override
    public void deposit(BigDecimal amount) throws InvalidAmountException {
        super.deposit(amount);
        transactionCount++;
    }

    /**
     * Takes money out and counts the withdrawal against this month's
     * allowance.
     *
     * <p>As with {@link #deposit(BigDecimal)}, the superclass runs first so
     * that a refused amount never reaches the counter. A withdrawal that is
     * only partly filled still counts as one transaction: money moved, and
     * the specification gives no reason to treat it otherwise.</p>
     *
     * @param amount how much to take out, greater than zero
     * @return the amount actually withdrawn, which may be less than asked
     * @throws InvalidAmountException if the amount is zero or negative
     */
    @Override
    public BigDecimal withdraw(BigDecimal amount) throws InvalidAmountException {
        BigDecimal actual = super.withdraw(amount);
        transactionCount++;
        return actual;
    }

    /**
     * Charges for this month's chargeable transactions and starts next
     * month's count from zero.
     *
     * <p>Worked through on the sample run: the checking account takes a
     * deposit, two withdrawals and another deposit, which is four
     * transactions. Two are free, so two are chargeable, which is $6.00
     * against a $100.00 balance and leaves $94.00.</p>
     */
    @Override
    public void applyEndOfMonth() {
        int chargeable = Math.max(0, transactionCount - FREE_LIMIT);
        balance = balance.subtract(FEE.multiply(new BigDecimal(chargeable)));
        transactionCount = 0;
    }

    /**
     * Reports how many transactions have been made this month, so a test
     * can check the count without waiting for the end of the month.
     *
     * @return deposits plus withdrawals since the last end-of-month run
     */
    public int getTransactionCount() {
        return transactionCount;
    }

    /**
     * Names this kind of account.
     *
     * @return the label for this account type
     */
    @Override
    public String getAccountType() {
        return "Checking";
    }
}
