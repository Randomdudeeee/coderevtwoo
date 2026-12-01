# CODE_REVIEW.md

**Project:** BankingSystem.java (console banking program)
**Review type:** Static code review (findings only; no corrections applied yet)
**Reviewer:** _<your name>_
**Date:** _<date>_

---

## 1. Summary

The program compiles and runs for the "happy path" (valid menu choice, valid positive amount). However, it has serious problems in input validation, exception handling, encapsulation, and design. A user can **increase their balance by withdrawing a negative amount**, **decrease it by depositing a negative amount**, and **crash the program by typing letters**. The code is also written as a single static class, which makes it hard to reuse and impossible to unit test cleanly.

**Total findings: 16** (2 Critical, 5 High, 6 Medium, 3 Low)

| # | Category | Finding | Severity |
|---|----------|---------|----------|
| 1 | Logical errors / Input validation | Deposit accepts negative and zero amounts | Critical |
| 2 | Logical errors / Input validation | Withdrawal accepts negative and zero amounts | Critical |
| 3 | Exception handling | Non-numeric input crashes the program (`InputMismatchException`) | High |
| 4 | Input validation | `NaN` and `Infinity` are accepted by `nextDouble()` | High |
| 5 | Encapsulation | Account fields are package-private and `static` | High |
| 6 | Security | No authentication; hard-coded account data | High |
| 7 | Software reliability | `double` used for money (rounding errors) | High |
| 8 | Naming conventions | Cryptic names: `a`, `sc`, `display` | Medium |
| 9 | Maintainability | Business logic mixed with console I/O | Medium |
| 10 | Maintainability | Only one account is possible (all static state) | Medium |
| 11 | Software reliability | No upper limit / overflow check; invalid states not prevented | Medium |
| 12 | Exception handling | End of input (`NoSuchElementException`) and `Scanner` never closed | Medium |
| 13 | Code formatting | Excess blank lines, magic numbers, long `if/else` chain, duplicated code | Medium |
| 14 | Testing | No test cases exist | Medium |
| 15 | Output / reliability | Balance printed as raw `double` (e.g. `1000.0`, `1.0E7`) | Low |
| 16 | Maintainability | No comments or Javadoc; redundant initialization | Low |

---

## 2. Detailed Findings

### Finding 1 — Deposit accepts negative and zero amounts
- **Category:** Logical errors / Input validation
- **Severity:** Critical
- **Location:** `deposit(double a)`
- **Description:** `deposit` adds `a` to `balance` without checking its value. Depositing `-500` runs `balance = balance + (-500)`, so the program prints "Deposit successful!" while actually **removing** money. Depositing `0` is also reported as successful.
- **Impact:** Bypasses the "Insufficient balance" check in `withdraw`, and the balance can become negative.
- **Recommendation:** Reject any deposit where `amount <= 0` and print a clear error message.

### Finding 2 — Withdrawal accepts negative and zero amounts
- **Category:** Logical errors / Input validation
- **Severity:** Critical
- **Location:** `withdraw(double a)`
- **Description:** The only check is `a <= balance`. A negative value such as `-1000` always passes, so `balance = balance - (-1000)` **adds** money. Withdrawing `0` is also reported as "Withdrawal successful!".
- **Impact:** Users can create money from nothing.
- **Recommendation:** Require `amount > 0` before checking `amount <= balance`.

### Finding 3 — Non-numeric input crashes the program
- **Category:** Exception handling
- **Severity:** High
- **Location:** `main` — `sc.nextInt()` and `sc.nextDouble()`
- **Description:** If the user types `abc` at the menu or amount prompt, Scanner throws `InputMismatchException`. There is no `try/catch`, so the program terminates with a stack trace.
- **Impact:** Poor user experience and an easy denial-of-service for the console app.
- **Recommendation:** Wrap input in `try/catch`, discard the bad token (`sc.next()` or `sc.nextLine()`), show a friendly message, and re-prompt. Alternatively, read lines and parse with validation, or use `hasNextInt()` / `hasNextDouble()`.

### Finding 4 — `NaN` and `Infinity` are accepted as amounts
- **Category:** Input validation
- **Severity:** High
- **Location:** `main` — `sc.nextDouble()`
- **Description:** `Scanner.nextDouble()` can parse the text `NaN` and `Infinity`. Depositing `Infinity` makes the balance infinite; depositing `NaN` makes every later comparison false and corrupts the balance permanently.
- **Impact:** Account balance becomes unusable.
- **Recommendation:** Validate with `Double.isNaN()` / `Double.isInfinite()`, or parse amounts as `BigDecimal` which rejects these values.

### Finding 5 — Account data is not encapsulated
- **Category:** Encapsulation
- **Severity:** High
- **Location:** `static String accountName`, `static double balance`
- **Description:** Both fields have default (package-private) access and are `static`. Any class in the same package can read or change `balance` directly (`BankingSystem.balance = 999999;`) and skip all rules.
- **Impact:** Business rules in `deposit`/`withdraw` can be bypassed; account state cannot be trusted.
- **Recommendation:** Make fields `private`, move them into an `Account` class, and expose behavior through methods (`deposit`, `withdraw`, `getBalance`) with no public setter for balance.

### Finding 6 — No authentication and hard-coded account data
- **Category:** Security
- **Severity:** High
- **Location:** Field initializers; `main`
- **Description:** Anyone who runs the program is automatically "John" with a balance of 1000. There is no login, PIN, or password. The balance and name are hard-coded in source.
- **Impact:** Sensitive account data and operations are fully exposed.
- **Recommendation:** Add authentication (e.g. PIN with limited attempts), load account data from a secure source, and avoid hard-coding sensitive values. Consider logging transactions for auditing.

### Finding 7 — `double` used for monetary values
- **Category:** Software reliability
- **Severity:** High
- **Location:** `balance`, method parameters
- **Description:** `double` is a binary floating-point type and cannot represent many decimal values exactly (e.g. `0.1 + 0.2 = 0.30000000000000004`). Repeated transactions accumulate rounding errors.
- **Impact:** Incorrect balances and failed comparisons such as `a <= balance` on amounts that should be equal.
- **Recommendation:** Use `BigDecimal` (with a fixed scale and rounding mode) or store amounts as integer cents.

### Finding 8 — Cryptic naming
- **Category:** Naming conventions
- **Severity:** Medium
- **Location:** Parameter `a`; variable `sc`; method `display`; variable `choice`
- **Description:** The parameter `a` in `deposit` and `withdraw` does not say what it represents. `sc` is an unclear abbreviation. `display()` does not say what is being displayed.
- **Impact:** Reduced readability and maintainability.
- **Recommendation:** Rename to `amount`, `scanner`, and `displayAccount()` (or `printAccountDetails()`). Use descriptive names for any menu option constants (e.g. `OPTION_DEPOSIT`).

### Finding 9 — Business logic mixed with console output
- **Category:** Maintainability
- **Severity:** Medium
- **Location:** `deposit`, `withdraw`, `display`
- **Description:** Methods that change the balance also print messages with `System.out.println`. The same logic cannot be reused in a GUI, web app, or test without also producing console output.
- **Impact:** Low reusability; hard to test.
- **Recommendation:** Let the business methods return a result (boolean, status enum, or throw a custom exception), and let the UI layer decide what to print.

### Finding 10 — Only one account can ever exist
- **Category:** Maintainability
- **Severity:** Medium
- **Location:** Entire class (all members are `static`)
- **Description:** Because state is static, there is exactly one global account. The design cannot represent multiple customers or multiple instances for testing.
- **Impact:** Not extensible; not object-oriented.
- **Recommendation:** Create an `Account` class with instance fields and a constructor, and have `BankingSystem` only handle the menu.

### Finding 11 — Invalid account states are not prevented
- **Category:** Software reliability
- **Severity:** Medium
- **Location:** `deposit`, `withdraw`
- **Description:** There is no guarantee (class invariant) that the balance stays `>= 0` and finite. There is also no maximum deposit or overflow handling, and no minimum balance or daily limit rules.
- **Impact:** The account can enter states that are invalid for a bank (negative, NaN, infinite).
- **Recommendation:** Enforce invariants inside the `Account` class; reject any operation that would break them.

### Finding 12 — End of input and resource handling
- **Category:** Exception handling
- **Severity:** Medium
- **Location:** `main` — `Scanner sc`
- **Description:** If input ends (e.g. Ctrl+D / Ctrl+Z or piped input runs out), `nextInt()` throws `NoSuchElementException`. Also, the `Scanner` is never closed.
- **Impact:** Crash on unexpected input termination; resource leak warning in IDEs.
- **Recommendation:** Use try-with-resources (`try (Scanner scanner = new Scanner(System.in)) { ... }`) and handle `NoSuchElementException`.

### Finding 13 — Formatting, magic numbers, and duplicated code
- **Category:** Code formatting
- **Severity:** Medium
- **Location:** `main`
- **Description:**
  - Many unnecessary blank lines (after `{`, before `}`) make the code longer without adding clarity.
  - Menu options `1`–`4` are "magic numbers".
  - A long `if / else if` chain is used instead of `switch`.
  - The "Enter amount" prompt and `double amount = sc.nextDouble();` are duplicated in options 2 and 3.
  - The menu text is printed inline and not separated into a method.
- **Impact:** Harder to read and to modify (changing one option means touching several places).
- **Recommendation:** Use consistent spacing, a `switch` statement, named constants or an `enum`, and helper methods like `showMenu()` and `readAmount()`.

### Finding 14 — No test cases
- **Category:** Testing
- **Severity:** Medium
- **Location:** Whole project
- **Description:** No unit tests or documented test plan exist. Because everything is static and prints directly, the current code is also very hard to test.
- **Impact:** Bugs such as findings 1–4 go unnoticed.
- **Recommendation:** Add JUnit tests (see Section 3) after refactoring into a testable `Account` class.

### Finding 15 — Raw `double` output for balances
- **Category:** Software reliability / presentation
- **Severity:** Low
- **Location:** `System.out.println("New Balance: " + balance)`
- **Description:** Concatenating a `double` prints values like `1000.0`, `1250.5`, or `1.0E7` for large numbers, and may show long decimals such as `999.9000000000001`.
- **Impact:** Confusing, unprofessional output.
- **Recommendation:** Format with `System.out.printf("%.2f", ...)`, `String.format`, or `NumberFormat.getCurrencyInstance()`.

### Finding 16 — No documentation and redundant initialization
- **Category:** Maintainability
- **Severity:** Low
- **Location:** Whole file; `int choice = 0;`
- **Description:** There are no comments or Javadoc describing the purpose of the class or methods, their parameters, or error behavior. `choice` is initialized to `0` although it is immediately overwritten inside the loop.
- **Impact:** New developers must read all the code to understand it.
- **Recommendation:** Add Javadoc for public methods and a short class description; declare variables where they are first needed.

---

## 3. Missing Test Cases (Testing Category)

The following tests should exist but currently do not.

| ID | Scenario | Input | Expected result | Current behavior |
|----|----------|-------|-----------------|------------------|
| T1 | Valid deposit | 500 | Balance 1500 | Works |
| T2 | Valid withdrawal | 300 | Balance 700 | Works |
| T3 | Withdraw exact balance | 1000 | Balance 0 | Works |
| T4 | Withdraw more than balance | 1500 | "Insufficient balance", balance unchanged | Works |
| T5 | Deposit negative amount | -100 | Rejected, balance unchanged | **Fails** — balance decreases |
| T6 | Withdraw negative amount | -100 | Rejected, balance unchanged | **Fails** — balance increases |
| T7 | Deposit zero | 0 | Rejected | **Fails** — "successful" |
| T8 | Withdraw zero | 0 | Rejected | **Fails** — "successful" |
| T9 | Non-numeric menu choice | `abc` | Friendly error, re-prompt | **Fails** — crash |
| T10 | Non-numeric amount | `ten` | Friendly error, re-prompt | **Fails** — crash |
| T11 | Amount `NaN` / `Infinity` | `NaN` | Rejected | **Fails** — balance corrupted |
| T12 | Invalid menu number | 9 | "Invalid choice." | Works |
| T13 | Decimal precision | Deposit 0.1 then 0.2 | Balance exactly 1000.30 | **Fails** — floating-point error |
| T14 | Very large amount | 1e308 twice | Rejected / handled | **Fails** — becomes `Infinity` |
| T15 | Input ends unexpectedly | EOF | Graceful exit | **Fails** — exception |
| T16 | Exit option | 4 | Prints goodbye and exits | Works |

---

## 4. Coverage of the Review Guide

| Category | Findings |
|----------|----------|
| Naming conventions | 8 |
| Code formatting | 13 |
| Logical errors | 1, 2 |
| Input validation | 1, 2, 4 |
| Exception handling | 3, 12 |
| Encapsulation | 5 |
| Security | 6 |
| Maintainability | 9, 10, 16 |
| Software reliability | 7, 11, 15 |
| Testing | 14 (and Section 3) |

---

## 5. Conclusion and Next Steps

The most urgent problems are the **missing amount validation (Findings 1, 2, 4)** and the **unhandled input exceptions (Finding 3)**, since they allow incorrect balances or crashes during normal use. The next priorities are the **encapsulation/design refactor** (Findings 5, 9, 10) and **using `BigDecimal`** (Finding 7).

Corrections will be applied **after** this review is submitted, in this order:
1. Fix input validation (Findings 1, 2, 4).
2. Add exception handling (Findings 3, 12).
3. Refactor to an `Account` class with private fields (Findings 5, 9, 10, 11).
4. Switch to `BigDecimal` and formatted output (Findings 7, 15).
5. Clean up naming, formatting, and documentation (Findings 8, 13, 16).
6. Write JUnit tests for T1–T16 (Finding 14).
