import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * File:    RegularAccount.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: The standard savings account. Earns the highest interest rate
 *          of the three, pays no transaction fee, and is charged a flat
 *          monthly maintenance fee.
 *
 * <p>The higher rate is not a mistake: the specification gives Regular 6%
 * against Gold's 5%. Gold's advantage is the unlimited withdrawal and the
 * absence of a maintenance fee, not the rate. On a $100.00 balance over one
 * month Regular finishes at $96.00 and Gold at $105.00, which is why the
 * sample run still names the Gold holder as the largest account owner.</p>
 *
 * <p>Keeps the withdrawal rule inherited from {@link Account}: ask for
 * more than is there and only what is there is paid out.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class RegularAccount extends Account {

    /** Version marker so saved files stay readable as the class evolves. */
    private static final long serialVersionUID = 1L;

    /** Fixed monthly interest, as a fraction rather than a percentage. */
    private static final BigDecimal RATE = new BigDecimal("0.06");

    /** Flat monthly maintenance fee in dollars. */
    private static final BigDecimal FEE = new BigDecimal("10.00");

    /**
     * Opens an empty regular account.
     *
     * @param number   the number this account is filed under
     * @param customer the person who owns it
     */
    public RegularAccount(int number, Customer customer) {
        super(number, customer);
    }

    /**
     * Adds one month of interest and then takes the maintenance fee.
     *
     * <p>The order matters and is fixed by the sample run. Interest first
     * puts a $100.00 balance at $96.00 and the bank total at the $295.00 the
     * transcript reports; taking the fee first would give $95.40 and a total
     * of $294.40.</p>
     *
     * <p>Interest is rounded to two decimal places before the fee is
     * subtracted, so the stored balance is always a whole number of cents.</p>
     */
    @Override
    public void applyEndOfMonth() {
        balance = balance.multiply(BigDecimal.ONE.add(RATE))
                         .setScale(2, RoundingMode.HALF_UP)
                         .subtract(FEE);
    }

    /**
     * Names this kind of account.
     *
     * @return the label for this account type
     */
    @Override
    public String getAccountType() {
        return "Regular";
    }
}
