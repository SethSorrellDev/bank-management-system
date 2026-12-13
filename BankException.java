/**
 * File:    BankException.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: Base class for every error the banking system raises, so the
 *          console can recover from any of them in one place.
 *
 * <p>Having one parent means a caller that does not care which thing went
 * wrong can write a single {@code catch (BankException e)} and print the
 * message. A caller that does care catches the subclasses first.</p>
 *
 * <p>Checked, not a RuntimeException: an account that is not there is a
 * normal thing for an operator to type, not a programming defect, so the
 * compiler should force the console to handle it.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class BankException extends Exception {

    /** Version marker for serialization of this exception type. */
    private static final long serialVersionUID = 1L;

    /**
     * Builds a bank error carrying a message for the operator.
     *
     * @param message the text shown to the operator
     */
    public BankException(String message) {
        super(message);
    }
}
