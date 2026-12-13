import java.math.BigDecimal;

/**
 * File:    BankStatistics.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: The simple report menu option 9 shows: the bank's total, its
 *          average balance, how many accounts are empty, and who holds the
 *          largest one.
 *
 * <p>A small immutable value object rather than four separate getters on
 * {@link Bank}. Gathering them into one object means the four figures are
 * all read from the same single pass over the accounts, so they are
 * guaranteed to describe the same moment, and it gives the report a place
 * to live that is not the console and not the account collection.</p>
 *
 * <p>All four fields are final and set once in the constructor. A report
 * is a snapshot; changing one afterwards would make it a lie about the
 * moment it was taken.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class BankStatistics {

    /** Every dollar the bank is holding. */
    private final BigDecimal total;

    /** The mean balance across all accounts. */
    private final BigDecimal average;

    /** How many accounts are sitting at exactly zero. */
    private final int zeroCount;

    /** The name on the largest account, or "N/A" when there are none. */
    private final String largestOwner;

    /**
     * Records one snapshot of the bank's figures.
     *
     * @param total        every dollar the bank is holding
     * @param average      the mean balance across all accounts
     * @param zeroCount    how many accounts hold nothing
     * @param largestOwner the name on the largest account
     */
    public BankStatistics(BigDecimal total, BigDecimal average,
                          int zeroCount, String largestOwner) {
        this.total = total;
        this.average = average;
        this.zeroCount = zeroCount;
        this.largestOwner = largestOwner;
    }

    /**
     * Gives the bank's total holdings.
     *
     * @return every dollar the bank is holding
     */
    public BigDecimal getTotal() {
        return total;
    }

    /**
     * Gives the mean balance.
     *
     * @return the average balance across all accounts
     */
    public BigDecimal getAverage() {
        return average;
    }

    /**
     * Gives the count of empty accounts.
     *
     * @return how many accounts hold nothing
     */
    public int getZeroCount() {
        return zeroCount;
    }

    /**
     * Gives the name on the largest account.
     *
     * @return the largest account's owner, or "N/A" when there are none
     */
    public String getLargestOwner() {
        return largestOwner;
    }

    /**
     * The block printed by menu option 9.
     *
     * <p>The two money figures are printed through {@code doubleValue()}
     * rather than BigDecimal's own {@code toString()}. BigDecimal keeps its
     * scale, so a total of "295.00" would print with both decimal places,
     * where the expected output in the sample run reads 295.0; and the
     * average is carried at sixteen significant digits so that it prints as
     * 98.33333333333333, exactly as the transcript shows, rather than
     * rounded to the nearest cent.</p>
     *
     * @return the bank statistics, formatted as in the sample run
     */
    @Override
    public String toString() {
        String nl = System.lineSeparator();
        return "Bank statistics:" + nl
             + "================" + nl
             + "Total bank balance: " + total.doubleValue() + nl
             + "Average balance: " + average.doubleValue() + nl
             + "Number of empty accounts: " + zeroCount + nl
             + "Largest account owner: " + largestOwner;
    }
}
