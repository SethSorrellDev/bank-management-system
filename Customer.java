import java.io.Serializable;

/**
 * File:    Customer.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: The person an account belongs to; the aggregated party in the
 *          Account-to-Customer relationship the specification requires.
 *
 * <p>An {@link Account} does not <em>inherit</em> from Customer, because an
 * account is not a kind of person; it <em>has</em> a Customer. Keeping the
 * two apart is what lets one person hold several accounts - which the
 * specification explicitly allows - without their name and ID being copied
 * into each one, where the copies could drift out of step.</p>
 *
 * <p>Both fields are final. A customer's identity does not change once the
 * account is open; a correction would be a new Customer object, which keeps
 * the old one safe to hand out to anybody who asks.</p>
 *
 * <p>Serializable so that {@link BankStorage} can write customers to disk
 * along with the accounts that hold them.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class Customer implements Serializable {

    /** Version marker so saved files stay readable as the class evolves. */
    private static final long serialVersionUID = 1L;

    /** The bank's internal identifier for this customer. */
    private final int customerId;

    /** The customer's full name as the operator typed it. */
    private final String name;

    /**
     * Records a new account holder.
     *
     * @param id   the bank's identifier for this customer
     * @param name the customer's full name
     */
    public Customer(int id, String name) {
        this.customerId = id;
        this.name = name;
    }

    /**
     * Gives the customer's identifier, shown on the account details block.
     *
     * @return the bank's identifier for this customer
     */
    public int getCustomerId() {
        return customerId;
    }

    /**
     * Gives the customer's name, used by the "Largest account owner" line.
     *
     * @return the customer's full name
     */
    public String getName() {
        return name;
    }
}
