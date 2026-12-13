/**
 * File:    AccountNotFoundException.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: Raised when the operator names an account number the bank does
 *          not hold.
 *
 * <p>This is the most common thing to go wrong in a session, which is why
 * {@link BankException} was made checked in the first place: the operator
 * mistyping "12" for "2" is expected traffic, not a defect, and the console
 * must be forced to deal with it rather than crash.</p>
 *
 * <p>The account number that failed is kept as a field as well as being
 * folded into the message. The message is for the human; the field is for
 * any caller that wants to react programmatically, for example by offering
 * to create the missing account.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class AccountNotFoundException extends BankException {

    /** Version marker for serialization of this exception type. */
    private static final long serialVersionUID = 1L;

    /** The account number that could not be located. */
    private final int accountNumber;

    /**
     * Builds the error for a lookup that came up empty.
     *
     * @param number the account number that was searched for and not found
     */
    public AccountNotFoundException(int number) {
        super("Account number not found!");
        this.accountNumber = number;
    }

    /**
     * Gives back the number that failed, for callers that want to react to
     * it rather than only print the message.
     *
     * @return the account number that could not be located
     */
    public int getAccountNumber() {
        return accountNumber;
    }
}
