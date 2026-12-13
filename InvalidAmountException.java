/**
 * File:    InvalidAmountException.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: Raised when a deposit or withdrawal is given an amount that
 *          makes no sense: zero, negative, or not a number at all.
 *
 * <p>This exists so that a negative deposit cannot be used as a back door
 * withdrawal. Without it, {@code deposit(-500)} would quietly drain an
 * account while bypassing {@link Account#withdraw(java.math.BigDecimal)}
 * and the pay-out-only-what-is-there rule that lives there - and on a
 * Checking account it would also dodge the transaction count that the
 * monthly fee is worked out from.</p>
 *
 * <p>Takes a message rather than the offending number, because the two
 * cases it covers are not the same shape: sometimes there is a parsed
 * amount to report back, and sometimes the operator typed a word and there
 * is no number at all.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class InvalidAmountException extends BankException {

    /** Version marker for serialization of this exception type. */
    private static final long serialVersionUID = 1L;

    /**
     * Builds the error for an amount that cannot be used.
     *
     * @param message what to tell the operator
     */
    public InvalidAmountException(String message) {
        super(message);
    }
}
