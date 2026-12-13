import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * File:    GoldAccount.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: The premium account. Earns fixed monthly interest, pays no
 *          transaction or maintenance fee, and is the only account whose
 *          holder may withdraw without limit.
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class GoldAccount extends Account {

    /** Version marker so saved files stay readable as the class evolves. */
    private static final long serialVersionUID = 1L;

    /** Fixed monthly interest, as a fraction rather than a percentage. */
    private static final BigDecimal RATE = new BigDecimal("0.05");

    /**
     * Opens an empty gold account.
     *
     * @param number   the number this account is filed under
     * @param customer the person who owns it
     */
    public GoldAccount(int number, Customer customer) {
        super(number, customer);
    }

    /**
     * Pays out the full amount asked for, whatever the balance.
     *
     * <p>Overrides the rule in {@link Account} because the specification
     * singles this type out: a Gold holder can withdraw indefinitely, where
     * Checking and Regular are limited to the money actually there. A Gold
     * balance is therefore the only one that can go negative from a
     * withdrawal, and the return value is always the full amount asked for
     * rather than whatever happened to be available.</p>
     *
     * <p>Zero and negative amounts are still refused. "Withdraw
     * indefinitely" is about how much may be taken out, not a licence to
     * deposit money by withdrawing a negative number.</p>
     *
     * @param amount how much to take out, greater than zero
     * @return the amount withdrawn, always the full amount requested
     * @throws InvalidAmountException if the amount is zero or negative
     */
    @Override
    public BigDecimal withdraw(BigDecimal amount) throws InvalidAmountException {
        requirePositive(amount);
        balance = balance.subtract(amount);
        return amount;
    }

    /**
     * Adds one month of interest. No fee of any kind applies to this type.
     *
     * <p>The result is rounded back to two decimal places. Interest on an
     * odd balance produces fractions of a cent, and a balance that keeps
     * them would grow a longer and longer tail of digits every month.</p>
     */
    @Override
    public void applyEndOfMonth() {
        balance = balance.multiply(BigDecimal.ONE.add(RATE))
                         .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Names this kind of account.
     *
     * @return the label for this account type
     */
    @Override
    public String getAccountType() {
        return "Gold";
    }
}
