# Simple Banking System

**Course:** CSCI-C 155 — Course Project
**Team:** Seth Sorrell and Ryan Perry
**Date:** November 21, 2026
**Version:** 1.0

A console banking system for the bank described in the project specification.
It supports Checking, Gold, and Regular accounts, the ten operator tasks,
end-of-month interest and fee processing, bank statistics, and — as the
optional extra credit — retention of all data between program runs.

Every error the operator can cause is reported and recovered from. Nothing
that can be typed at the keyboard ends the program except choosing to exit.

---

## Building and running

All classes are in the default package, so no directory structure is needed.
From the folder containing the `.java` files:

```
javac *.java
java BankApp
```

Tested against OpenJDK 21. Nothing outside the standard library is used.

**To reproduce the posted sample run exactly,** start from a clean slate —
the program now loads any previously saved bank on startup:

```
rm bank.dat          (del bank.dat on Windows)
java BankApp < sample-run-input.txt
```

To run the test suite described under **Testing**:

```
java BankTester
```

---

## Account rules, as specified

| | Checking | Gold | Regular |
|---|---|---|---|
| Interest | none | 5% monthly | 6% monthly |
| Transaction fee | first 2 free, then $3 each | none | none |
| Maintenance fee | none | none | $10 monthly |
| Withdrawal past the balance | pays out only what is there | **unlimited** — may go negative | pays out only what is there |

Two points look like mistakes and are not:

**Regular earns a higher rate than Gold** (6% against 5%). Gold's advantages
are the unlimited withdrawal and the absence of a maintenance fee, not the
rate. Over one month on $100.00, Regular finishes at $96.00 and Gold at
$105.00 — which is why the sample run still names the Gold holder as the
largest account owner.

**Gold is the only account that can go negative from a withdrawal.** The
specification singles it out: a Gold holder may withdraw indefinitely.

### Two details the specification leaves open

Both are settled by the posted sample run rather than by the text.

**Interest is applied before the maintenance fee** on Regular accounts.
Interest first puts a $100.00 balance at $96.00 and the bank total at the
$295.00 the transcript reports; fee-first would give $95.40 and a total of
$294.40.

**Checking fees are charged only at the end of the month**, not as each
transaction happens. After three transactions the sample run displays the
checking account at exactly $0.00, which it could not be if the third
transaction had already cost it $3.00.

---

## Design

### UML class diagram

![UML class diagram of the banking system](BankingSystem_UML.png)

The diagram shows every class in the system with all of its fields and
methods, matching the submitted code. Static members are underlined, and a
legend at the bottom explains the arrows. `BankTester` is left out because it
tests the system rather than being part of it.

### Inheritance — the `is-a` relationships

`Account` → `CheckingAccount`, `GoldAccount`, `RegularAccount`, as the
specification requires. `Account` is abstract because there is no "generic
account" on the menu, so `new Account(...)` should be a compile error rather
than a runtime surprise.

The payoff is `Bank.applyEndOfMonth()`:

```java
for (Account account : accounts.values()) {
    account.applyEndOfMonth();
}
```

Three lines, no `switch`, no `instanceof`. A fourth account tier would be one
new class and no change to `Bank` at all.

`BankException` → `AccountNotFoundException`, `InvalidAmountException`. All
checked, not `RuntimeException`: a mistyped account number is normal operator
traffic, not a programming defect, so the compiler should force the console to
handle it. One shared parent is what lets the whole menu loop sit inside a
single `catch (BankException e)`.

### Aggregation and use — how the objects connect

`Account` **has-a** `Customer`, the relationship the specification names. An
account is not a kind of person, so this is reference, not inheritance.
Keeping `Customer` separate means a person's name and ID live in one object
rather than being copied into every account they hold — which matters because
the specification explicitly allows one customer to hold many accounts.

`Bank` **uses** `Account`. The UML draws this as a "uses" arrow rather than an
aggregation diamond, as the professor recommended when he reviewed the design:
the bank holds and operates on the accounts, but `Account`–`Customer` is the
design's one aggregation. The accounts are held in a
`LinkedHashMap<Integer, Account>`. The hashing gives constant-time lookup by
account number, which is the first thing every menu option does. The "linked"
part preserves opening order, which the statistics depend on: when two
accounts tie for the largest balance, the sample run expects the one opened
first.

### Money is `BigDecimal`, not `double`

A balance is an exact number of cents. Binary floating point cannot represent
values like 0.10 exactly, so repeated interest and fees on a `double` drift
away from the true figure. `BigDecimal` is exact and makes the rounding policy
explicit at each step.

This creates one wrinkle worth knowing about. The expected output shows
unrounded values — `Total bank balance: 295.0` and
`Average balance: 98.33333333333333` — but `BigDecimal` keeps its scale, so
`295.00` would print with both decimals. Both display sites therefore print
through `doubleValue()`, and the average is carried at sixteen significant
digits (`MathContext.DECIMAL64`) rather than rounded to the cent. A plain
`BigDecimal` division would have thrown instead, because one third does not
terminate in decimal and `BigDecimal` refuses to guess a precision.

### Separation of concerns

`BankConsole` is the only class that performs input or output, apart from the
disk warnings in `BankStorage`. The model returns values and throws; the
console decides what is shown. That is why every message could be matched to
the sample run without touching the model, and it is what lets `BankTester`
drive the same `Bank` class with no console at all.

### Input handling

Input is read one whole line at a time and parsed by hand rather than through
`Scanner.nextInt()`. Mixing `nextInt()` and `nextLine()` leaves the newline in
the buffer, so the next prompt for a customer name reads an empty string and
races past without stopping — a classic source of "the program skipped my
input" bugs. Reading lines also means a typo like `abc` where an amount
belongs becomes a reported error rather than an uncaught crash.

Amounts are built from the operator's text straight into `BigDecimal`, never
via `double`, so what was typed is what is stored.

---

## Extra credit: retention between runs

`BankStorage` saves and restores the whole bank using Java object
serialization. `BankApp.main` loads on startup and saves on exit.

Serialization was chosen over JDBC because the entire state of the system is
one `Bank` object that already owns everything beneath it. One `writeObject`
call stores the bank, its map of accounts, every balance and transaction
count, and every customer — and reading it back rebuilds the exact object
graph, including which subclass each account was. A relational database would
mean flattening three account types into tables and reassembling them on load,
which is a great deal of work to store what is, here, a single object.

`Bank`, `Account` and its three subclasses, and `Customer` all implement
`Serializable` and carry a `serialVersionUID`.

The save file is `bank.dat` in the working directory. A missing file is the
normal first run and quietly produces an empty bank; a file that exists but
cannot be read is reported and also produces an empty bank, so a corrupt save
never stops the program from starting.

---

## Class documentation

### `BankApp` — entry point

| Method | Purpose |
|---|---|
| `main(String[])` | loads the saved bank, runs the console, saves on exit |

Deliberately tiny. Keeping `main` in its own class makes the start-up
sequence — load, run, save — visible in one short method, and keeps
`BankConsole` free of any knowledge that saving exists.

### `BankStorage` — persistence

| Member | Purpose |
|---|---|
| `FILE_NAME` | `bank.dat`, in the working directory |
| `save(Bank)` | writes the whole bank, replacing any previous save |
| `load()` | reads it back, or returns a new empty bank |
| `getFileName()` | reports the save file's name |

### `BankConsole` — the menu

| Method | Purpose |
|---|---|
| `run()` | shows the menu, performs the choice, repeats until Exit; one `catch (BankException)` covers every action |
| `showMenu()` | prints the menu and the choice prompt |
| `readChoice()` | reads and parses the selection; returns a sentinel for junk input or end of input |
| `createAccount(int)` | options 1–3; prompts for name, ID and number, builds the right subclass |
| `deposit()`, `withdraw()`, `displayAccount()`, `removeAccount()`, `applyEndOfMonth()`, `displayStatistics()` | options 4–9 |
| `reportSuccess(String)`, `reportFailure(String)` | print a result with the sample run's blank-line spacing |
| `readLine(String)`, `require(String)`, `parseInt(String, String)`, `parseAmount(String)` | prompting and parsing |

### `Bank` — the account collection

| Method | Purpose |
|---|---|
| `addAccount(Account)` | files a new account under its number |
| `findAccount(int)` | returns the account or throws `AccountNotFoundException` |
| `removeAccount(int)` | closes an account |
| `deposit(int, BigDecimal)` | finds and pays in |
| `withdraw(int, BigDecimal)` | finds and pays out; returns the amount actually withdrawn |
| `applyEndOfMonth()` | the polymorphic loop over every account |
| `getAccountCount()` | how many accounts are open |
| `getStatistics()` | one pass collecting all four report figures |

### `BankStatistics` — the report

Immutable snapshot of `total`, `average`, `zeroCount` and `largestOwner`, with
getters and a `toString()` that produces the block option 9 prints. Gathering
the four into one object means they all come from the same pass over the
accounts, so they describe the same moment.

### `Account` — abstract base

| Method | Purpose |
|---|---|
| `Account(int, Customer)` | opens at a zero balance |
| `deposit(BigDecimal)` | validates and adds |
| `withdraw(BigDecimal)` | the Checking/Regular rule; returns the amount actually paid out |
| `applyEndOfMonth()` | **abstract** |
| `getAccountType()` | **abstract** |
| `getAccountNumber()`, `getBalance()`, `getCustomer()` | accessors |
| `requirePositive(BigDecimal)` | shared validation for zero, negative and null amounts |
| `toString()` | the details block printed by option 6 |

### `CheckingAccount extends Account`

`FREE_LIMIT = 2`, `FEE = 3.00`, and a `transactionCount`. Overrides `deposit`
and `withdraw` to count transactions — calling `super` first, so a refused
amount never reaches the counter and never costs the customer $3.00.
`applyEndOfMonth()` charges for the chargeable transactions and resets the
count. `getTransactionCount()` exposes the count for testing.

### `GoldAccount extends Account`

`RATE = 0.05`. Overrides `withdraw` to pay the full amount whatever the
balance, returning the full amount asked for. `applyEndOfMonth()` adds
interest and rounds to the cent.

### `RegularAccount extends Account`

`RATE = 0.06`, `FEE = 10.00`. `applyEndOfMonth()` adds interest, rounds, then
subtracts the fee.

### `Customer`

Immutable `customerId` and `name`, with getters. Serializable.

### Exception classes

| Class | Raised when |
|---|---|
| `BankException` | checked parent; also thrown directly for bad menu input and non-numeric IDs |
| `AccountNotFoundException` | the operator names an account number the bank does not hold |
| `InvalidAmountException` | an amount is zero, negative, or not a number |

### `BankTester`

Not part of the banking system and not in the UML diagram; nothing in the
system refers to it. See **Testing**.

---

## Testing

`BankTester` is a self-checking suite covering every rule in the
specification, the figures the sample run reports, and the serialization
round-trip. Run `java BankTester`; it prints one line per rule and a final
count. **All 53 checks pass.**

It covers: the Checking free allowance and $3 fee, that the allowance resets
monthly, that a refused deposit is not counted as a transaction, that Checking
earns no interest, Gold's 5% and its unlimited withdrawal into negative
balances, Regular's 6% and $10 fee and their order, that Checking and Regular
pay out only what they hold and report how much that was, that a negative
balance pays out nothing, each exception type, the statistics including the
empty-bank and tied-balance cases, the full sample run transaction by
transaction, and a save/load round trip checking that balances, customers,
account subclasses and transaction counts all survive.

Two of the sample-run checks compare the *printed text* rather than the value,
because `295.00` and `295.0` are equal numbers but only one matches the
expected output.

The console itself was separately exercised with non-numeric menu choices,
out-of-range choices, empty input, non-numeric customer IDs and account
numbers, non-numeric amounts, negative and zero amounts, operations on missing
accounts, and statistics requested on an empty bank. None crashes the program;
each is reported and the menu redrawn.

---

## Challenges

**The professor's feedback on our UML.** We sent our UML diagram to the
professor before we started coding, as the specification recommends. He said
the design looked good, but recommended one change: we had drawn the
relationship between `Bank` and `Account` as an aggregation, and he suggested
showing it as a "uses" relationship instead, the same as the one between
`BankConsole` and `Bank`. We had thought of the bank as "having" its accounts
because it keeps them in a map. After his feedback we changed the diagram and
the documentation, and `Account`–`Customer` is now the only aggregation in
the design.

**Rules the specification didn't spell out.** Some account rules weren't
stated in the specification, so we worked them out backward from the sample
run's closing total of 295.0. The only way to reach that total from three
$100 accounts is: Checking $94 (four transactions, two free and two charged
$3 each), Gold $105 (5% interest), and Regular $96. That told us:
- Checking fees are counted during the month and charged at the end of the
  month, not taken out at each transaction.
- A withdrawal that is cut down to the available balance still counts as a
  transaction.
- Regular applies its 6% interest before the $10 fee. Taking the fee first
  gives $95.40, and the total no longer matches.
- When two accounts tie for the largest balance, the statistics name the
  account that was opened first.

**Matching the sample output exactly.** The trickiest output was the average
balance. The sample prints 98.33333333333333, not 98.33, because that is how
Java prints a `double`. We store money as `BigDecimal` to keep the math
exact, so we convert to `double` only when displaying it. The spacing was also
not consistent between screens: creating an account puts a blank line between
every prompt, but depositing and withdrawing don't. When we compared our
output to the sample line by line, we found layout differences we had missed
by eye: the menu's indentation, a missing blank line before the menu, a
divider line two characters too long, and a goodbye message the sample
doesn't have. We fixed all of them, and our output now matches the sample.

---

## Parts not completed

None. All ten menu operations, the three account types and their
end-of-month rules, the bank statistics, and the exception handling for
faulty user input are implemented. The optional extra credit, saving data
between program runs, is also implemented using Java serialization.

---

## Known bugs and limitations

Reported here rather than left to be discovered, as the specification asks.

1. **A monthly fee can push a Checking or Regular balance below zero.** The
   "only the money currently available is withdrawn" rule is written about
   *withdrawals*; the specification says nothing about what a fee should do to
   an account too small to cover it, so the fee applies in full. A checking
   account holding $1.00 with four transactions ends the month at −$5.00.

2. **A reused account number replaces the earlier account.** The simplifying
   assumptions say uniqueness is not accounted for, so duplicates are accepted
   rather than rejected — and because accounts live in a map keyed by number,
   the second one opened under a given number overwrites the first. A list
   would keep both but make every lookup a scan; the map was chosen for the
   lookup speed and the ordering, and this is the trade-off.

3. **A partially filled withdrawal still counts as a transaction.** Asking a
   Checking account for $150.00 when it holds $50.00 pays out $50.00 and
   counts one transaction toward the monthly fee.

4. **End-of-month can be run more than once in a session.** Nothing tracks
   which month it is, so applying it twice applies interest and fees twice.
   The specification says the function is used once at the end of a month and
   gives no way to detect a repeat.

5. **Saved data is only as current as the last clean exit.** The save happens
   when `run()` returns. Killing the program mid-session loses that session's
   changes.

---

## Verification against the posted sample run

Replaying the transcript reproduces every reported figure exactly:

| Checkpoint | Expected | Produced |
|---|---|---|
| Account 1 balance after the two withdrawals | `0.0` | `0.0` |
| Total bank balance (first statistics) | `200.0` | `200.0` |
| Average balance (first statistics) | `66.66666666666667` | `66.66666666666667` |
| Number of empty accounts (first) | `1` | `1` |
| Largest account owner (first) | `John Smith` | `John Smith` |
| Total bank balance (after end of month) | `295.0` | `295.0` |
| Average balance (after end of month) | `98.33333333333333` | `98.33333333333333` |
| Number of empty accounts (after) | `0` | `0` |
| Largest account owner (after) | `John Smith` | `John Smith` |

The end-of-month figures break down as: Checking $100.00 − $6.00 for two
chargeable transactions = $94.00; Gold $100.00 × 1.05 = $105.00; Regular
$100.00 × 1.06 − $10.00 = $96.00. Total $295.00.

---

## Files

| File | Role |
|---|---|
| `BankApp.java` | entry point; holds `main` |
| `BankStorage.java` | save and load (extra credit) |
| `BankConsole.java` | the menu; all input and output |
| `Bank.java` | the account collection and bank-wide operations |
| `BankStatistics.java` | the option 9 report as a value object |
| `Account.java` | abstract base for all accounts |
| `CheckingAccount.java` | transaction-fee account |
| `GoldAccount.java` | 5% interest, unlimited withdrawal |
| `RegularAccount.java` | 6% interest, $10 maintenance fee |
| `Customer.java` | the account holder; the aggregated party |
| `BankException.java` | checked parent of every bank error |
| `AccountNotFoundException.java` | unknown account number |
| `InvalidAmountException.java` | zero, negative, or unparseable amount |
| `BankTester.java` | self-checking test suite; not part of the system |
| `BankingSystem_UML.png` | the class diagram |
| `sample-run-input.txt` | the sample run as keystrokes, for replay |
