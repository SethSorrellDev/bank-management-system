import java.io.File;
import java.math.BigDecimal;

/**
 * File:    BankTester.java
 * Author:  Seth Sorrell and Ryan Perry
 * Date:    November 21, 2026
 * Course:  CSCI-C 155 - Course Project: Simple Banking System
 * Purpose: A self-checking test of every rule the specification states,
 *          plus the figures the posted sample run reports.
 *
 * <p>Run it with {@code java BankTester}. It prints one line per rule and
 * a final count; anything other than "0 failed" means the system no longer
 * does what the specification says. It is written with plain methods and
 * {@code System.out} rather than a testing framework so that it compiles
 * and runs with nothing installed beyond the JDK.</p>
 *
 * <p>This class is not part of the banking system and does not appear in
 * the UML diagram; nothing in the system refers to it. It exists because
 * the specification asks for the project to be tested thoroughly, and
 * because a rule that is only checked by hand stops being checked the
 * moment somebody is in a hurry.</p>
 *
 * <p>The serialization section writes and then deletes the real save file,
 * so run it when there is no bank you care about keeping.</p>
 *
 * @author  Seth Sorrell and Ryan Perry
 * @version 1.0
 */
public class BankTester {

    /** How many checks have passed so far. */
    private static int passed = 0;

    /** How many checks have failed so far. */
    private static int failed = 0;

    /**
     * Not meant to be instantiated; everything here is static.
     */
    private BankTester() {
    }

    /**
     * Runs every check and reports the totals.
     *
     * <p>Declares {@code throws BankException} rather than catching it
     * around each call. Inside a test that is the right way round: a bank
     * error thrown where none was expected should stop the run loudly, not
     * be swallowed and counted as a pass.</p>
     *
     * @param args not used
     * @throws BankException if a step that is supposed to succeed does not
     */
    public static void main(String[] args) throws BankException {
        System.out.println("Testing against the CSCI-C 155 project specification");
        System.out.println("====================================================");

        checkingRules();
        goldRules();
        regularRules();
        withdrawalRules();
        exceptionRules();
        statisticsRules();
        sampleRunRules();
        storageRules();

        System.out.println();
        System.out.println("====================================================");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    /** Checks the Checking account's transaction-fee rules. */
    private static void checkingRules() throws BankException {
        section("Checking: interest-free, 2 free transactions, then $3 each");

        CheckingAccount a = new CheckingAccount(1, new Customer(1, "Test"));
        a.deposit(money("100"));
        a.applyEndOfMonth();
        same("one transaction is free", "100.00", a.getBalance());

        CheckingAccount b = new CheckingAccount(2, new Customer(2, "Test"));
        b.deposit(money("100"));
        b.deposit(money("50"));
        b.applyEndOfMonth();
        same("two transactions are free", "150.00", b.getBalance());

        CheckingAccount c = new CheckingAccount(3, new Customer(3, "Test"));
        c.deposit(money("100"));
        c.deposit(money("50"));
        c.withdraw(money("25"));
        c.applyEndOfMonth();
        same("third transaction costs $3", "122.00", c.getBalance());

        CheckingAccount d = new CheckingAccount(4, new Customer(4, "Test"));
        for (int i = 0; i < 5; i++) {
            d.deposit(money("100"));
        }
        d.applyEndOfMonth();
        same("five transactions cost $9", "491.00", d.getBalance());

        CheckingAccount e = new CheckingAccount(5, new Customer(5, "Test"));
        e.deposit(money("100"));
        e.deposit(money("100"));
        e.deposit(money("100"));
        e.applyEndOfMonth();
        e.deposit(money("10"));
        e.applyEndOfMonth();
        same("the free allowance resets each month", "307.00", e.getBalance());

        CheckingAccount f = new CheckingAccount(6, new Customer(6, "Test"));
        f.deposit(money("100"));
        f.applyEndOfMonth();
        same("checking earns no interest", "100.00", f.getBalance());

        CheckingAccount g = new CheckingAccount(7, new Customer(7, "Test"));
        try {
            g.deposit(money("-5"));
        } catch (InvalidAmountException expected) {
            is("a refused deposit is not counted as a transaction",
               g.getTransactionCount() == 0);
        }
    }

    /** Checks the Gold account's interest and unlimited withdrawal. */
    private static void goldRules() throws BankException {
        section("Gold: 5% interest, no fees, unlimited withdrawal");

        GoldAccount a = new GoldAccount(10, new Customer(10, "Test"));
        a.deposit(money("100"));
        a.applyEndOfMonth();
        same("5% interest", "105.00", a.getBalance());

        GoldAccount b = new GoldAccount(11, new Customer(11, "Test"));
        b.deposit(money("100"));
        for (int i = 0; i < 10; i++) {
            b.deposit(money("10"));
        }
        b.applyEndOfMonth();
        same("no transaction fee however many transactions", "210.00", b.getBalance());

        GoldAccount c = new GoldAccount(12, new Customer(12, "Test"));
        c.deposit(money("100"));
        BigDecimal paid = c.withdraw(money("500"));
        same("may withdraw past the balance, going negative", "-400.00", c.getBalance());
        same("returns the full amount asked for", "500", paid);

        GoldAccount d = new GoldAccount(13, new Customer(13, "Test"));
        d.withdraw(money("250"));
        same("may withdraw from an empty account", "-250.00", d.getBalance());
    }

    /** Checks the Regular account's interest and maintenance fee. */
    private static void regularRules() throws BankException {
        section("Regular: 6% interest, then a $10 maintenance fee");

        RegularAccount a = new RegularAccount(20, new Customer(20, "Test"));
        a.deposit(money("100"));
        a.applyEndOfMonth();
        same("6% interest then $10 fee", "96.00", a.getBalance());

        RegularAccount b = new RegularAccount(21, new Customer(21, "Test"));
        b.deposit(money("1000"));
        b.applyEndOfMonth();
        same("interest is applied before the fee", "1050.00", b.getBalance());

        RegularAccount c = new RegularAccount(22, new Customer(22, "Test"));
        c.deposit(money("100"));
        for (int i = 0; i < 10; i++) {
            c.deposit(money("10"));
        }
        c.applyEndOfMonth();
        same("no transaction fee however many transactions", "202.00", c.getBalance());
    }

    /** Checks that Checking and Regular pay out only what they hold. */
    private static void withdrawalRules() throws BankException {
        section("Withdrawals: Checking and Regular pay out only what is there");

        CheckingAccount a = new CheckingAccount(30, new Customer(30, "Test"));
        a.deposit(money("50"));
        BigDecimal paid = a.withdraw(money("150"));
        same("checking empties rather than going negative", "0.00", a.getBalance());
        same("returns only what was actually paid out", "50.00", paid);

        RegularAccount b = new RegularAccount(31, new Customer(31, "Test"));
        b.deposit(money("50"));
        same("regular empties rather than going negative",
             "50.00", b.withdraw(money("150")));
        same("regular balance lands on zero", "0.00", b.getBalance());

        CheckingAccount c = new CheckingAccount(32, new Customer(32, "Test"));
        same("withdrawing from an empty account pays out nothing",
             "0.00", c.withdraw(money("100")));
        same("and leaves it at zero", "0.00", c.getBalance());

        CheckingAccount d = new CheckingAccount(33, new Customer(33, "Test"));
        for (int i = 0; i < 4; i++) {
            d.deposit(money("1"));
        }
        d.applyEndOfMonth();
        same("a fee larger than the balance may go negative", "-2.00", d.getBalance());
        d.withdraw(money("50"));
        same("a negative balance pays out nothing and does not rise",
             "-2.00", d.getBalance());
    }

    /** Checks that faulty input raises the right exception. */
    private static void exceptionRules() {
        section("Exceptions raised by faulty input");

        Bank bank = new Bank();
        bank.addAccount(new GoldAccount(40, new Customer(40, "Test")));

        try {
            bank.findAccount(999);
            fail("a missing account raises AccountNotFoundException");
        } catch (AccountNotFoundException e) {
            pass("a missing account raises AccountNotFoundException");
        }

        try {
            bank.removeAccount(999);
            fail("removing a missing account raises AccountNotFoundException");
        } catch (AccountNotFoundException e) {
            pass("removing a missing account raises AccountNotFoundException");
        }

        try {
            bank.deposit(40, money("-5"));
            fail("a negative deposit raises InvalidAmountException");
        } catch (BankException e) {
            is("a negative deposit raises InvalidAmountException",
               e instanceof InvalidAmountException);
        }

        try {
            bank.deposit(40, money("0"));
            fail("a zero deposit raises InvalidAmountException");
        } catch (BankException e) {
            is("a zero deposit raises InvalidAmountException",
               e instanceof InvalidAmountException);
        }

        try {
            bank.withdraw(40, money("-5"));
            fail("a negative withdrawal raises InvalidAmountException");
        } catch (BankException e) {
            is("a negative withdrawal raises InvalidAmountException",
               e instanceof InvalidAmountException);
        }

        is("every bank error shares the BankException parent",
           new AccountNotFoundException(1) instanceof BankException
                && new InvalidAmountException("x") instanceof BankException);
    }

    /** Checks the bank-wide statistics. */
    private static void statisticsRules() throws BankException {
        section("Bank statistics");

        BankStatistics empty = new Bank().getStatistics();
        same("average of an empty bank is zero, not NaN", "0", empty.getAverage());
        is("largest owner of an empty bank reads N/A",
           "N/A".equals(empty.getLargestOwner()));

        Bank bank = new Bank();
        bank.addAccount(new GoldAccount(60, new Customer(1, "First")));
        bank.addAccount(new RegularAccount(61, new Customer(2, "Second")));
        bank.deposit(60, money("100"));
        bank.deposit(61, money("100"));
        is("a tie on balance names the account opened first",
           "First".equals(bank.getStatistics().getLargestOwner()));

        bank.addAccount(new CheckingAccount(62, new Customer(3, "Third")));
        BankStatistics stats = bank.getStatistics();
        is("an unfunded account counts as empty", stats.getZeroCount() == 1);
        same("total is the sum of all balances", "200.00", stats.getTotal());

        // The simplifying assumptions say uniqueness is not accounted for.
        Bank reused = new Bank();
        reused.addAccount(new GoldAccount(50, new Customer(1, "First")));
        reused.addAccount(new CheckingAccount(50, new Customer(2, "Second")));
        is("a repeated account number is accepted, not rejected",
           reused.getAccountCount() == 1
                && "Second".equals(reused.findAccount(50).getCustomer().getName()));
    }

    /** Replays the posted sample run and checks its reported figures. */
    private static void sampleRunRules() throws BankException {
        section("The posted sample run, transaction by transaction");

        Bank bank = new Bank();
        bank.addAccount(new CheckingAccount(1, new Customer(1, "Awny")));
        bank.addAccount(new GoldAccount(2, new Customer(2, "John Smith")));
        bank.deposit(1, money("150"));
        bank.addAccount(new RegularAccount(3, new Customer(3, "jim Jones")));
        bank.deposit(3, money("100"));
        bank.deposit(2, money("100"));
        bank.withdraw(1, money("100"));
        bank.withdraw(1, money("150"));

        BankStatistics before = bank.getStatistics();
        same("account 1 is displayed at 0.0", "0.00", bank.findAccount(1).getBalance());
        shows("total bank balance prints as 200.0", "200.0",
              before.getTotal().doubleValue());
        shows("average balance prints as 66.66666666666667", "66.66666666666667",
              before.getAverage().doubleValue());
        is("one empty account", before.getZeroCount() == 1);
        is("largest account owner is John Smith",
           "John Smith".equals(before.getLargestOwner()));

        bank.deposit(1, money("100"));
        bank.applyEndOfMonth();

        BankStatistics after = bank.getStatistics();
        same("checking is charged for 2 of its 4 transactions",
             "94.00", bank.findAccount(1).getBalance());
        same("gold earns 5%", "105.00", bank.findAccount(2).getBalance());
        same("regular earns 6% then pays $10", "96.00", bank.findAccount(3).getBalance());
        shows("total bank balance prints as 295.0", "295.0",
              after.getTotal().doubleValue());
        shows("average balance prints as 98.33333333333333", "98.33333333333333",
              after.getAverage().doubleValue());
        is("no empty accounts", after.getZeroCount() == 0);
        is("largest account owner is still John Smith",
           "John Smith".equals(after.getLargestOwner()));
    }

    /** Checks the extra-credit save and load. */
    private static void storageRules() throws BankException {
        section("Serialization (extra credit): the bank survives a restart");

        File file = new File(BankStorage.getFileName());
        boolean existed = file.exists();
        if (existed) {
            System.out.println("   .... skipped: " + file.getName()
                    + " already exists and will not be overwritten by a test");
            return;
        }

        Bank original = new Bank();
        original.addAccount(new CheckingAccount(70, new Customer(70, "Ada Lovelace")));
        original.addAccount(new GoldAccount(71, new Customer(71, "Alan Turing")));
        original.deposit(70, money("100"));
        original.deposit(70, money("100"));
        original.deposit(70, money("100"));
        original.deposit(71, money("250"));

        BankStorage.save(original);
        Bank restored = BankStorage.load();

        is("both accounts come back", restored.getAccountCount() == 2);
        same("a balance survives the round trip",
             "300.00", restored.findAccount(70).getBalance());
        is("the customer survives the round trip",
           "Alan Turing".equals(restored.findAccount(71).getCustomer().getName()));
        is("the account subclass survives the round trip",
           restored.findAccount(70) instanceof CheckingAccount
                && restored.findAccount(71) instanceof GoldAccount);

        // The transaction count is the easiest thing to lose in a save,
        // because nothing displays it. Three deposits means one chargeable.
        restored.applyEndOfMonth();
        same("the checking transaction count survives the round trip",
             "297.00", restored.findAccount(70).getBalance());

        if (file.delete()) {
            pass("the test save file was cleaned up");
        } else {
            fail("the test save file could not be deleted: " + file.getName());
        }
    }

    // ---------------------------------------------------------------- helpers

    /**
     * Builds a money amount from text, the way the console does.
     *
     * @param text the amount as it would be typed
     * @return the amount as a BigDecimal
     */
    private static BigDecimal money(String text) {
        return new BigDecimal(text);
    }

    /**
     * Prints a heading for a group of checks.
     *
     * @param title what the group covers
     */
    private static void section(String title) {
        System.out.println();
        System.out.println("-- " + title);
    }

    /**
     * Checks an amount matches, comparing value and ignoring trailing
     * zeroes so that 100 and 100.00 count as equal.
     *
     * @param what     what is being checked, for the report
     * @param expected the amount the specification calls for
     * @param actual   the amount the system produced
     */
    private static void same(String what, String expected, BigDecimal actual) {
        if (actual != null && new BigDecimal(expected).compareTo(actual) == 0) {
            pass(what);
        } else {
            fail(what + "  (expected " + expected + ", got " + actual + ")");
        }
    }

    /**
     * Checks a figure prints exactly as the sample run shows it, which is
     * stricter than checking its value: 295.00 and 295.0 are equal numbers
     * but only one of them matches the expected output.
     *
     * @param what     what is being checked, for the report
     * @param expected the text the transcript shows
     * @param actual   the value the system would print
     */
    private static void shows(String what, String expected, double actual) {
        String printed = String.valueOf(actual);
        if (expected.equals(printed)) {
            pass(what);
        } else {
            fail(what + "  (expected \"" + expected + "\", printed \"" + printed + "\")");
        }
    }

    /**
     * Checks a condition holds.
     *
     * @param what      what is being checked, for the report
     * @param condition the result of the check
     */
    private static void is(String what, boolean condition) {
        if (condition) {
            pass(what);
        } else {
            fail(what);
        }
    }

    /**
     * Records a passing check.
     *
     * @param what what was checked
     */
    private static void pass(String what) {
        passed++;
        System.out.println("   PASS  " + what);
    }

    /**
     * Records a failing check.
     *
     * @param what what was checked
     */
    private static void fail(String what) {
        failed++;
        System.out.println("   FAIL  " + what);
    }
}
