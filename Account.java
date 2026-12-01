import java.math.BigDecimal;

/**
 * A bank account that protects its own state.
 *
 * Invariants (always true after any public method returns):
 *  - balance is never negative
 *  - balance never exceeds MAX_BALANCE
 *  - balance always has exactly 2 decimal places
 *
 * Fixes findings 1, 2, 4, 5, 7, 9, 10, 11 from CODE_REVIEW.md.
 */
public class Account {

    /** Largest balance the account may hold. */
    public static final BigDecimal MAX_BALANCE = new BigDecimal("1000000000.00");

    private static final int MONEY_SCALE = 2;

    private final String accountName;
    private BigDecimal balance;

    /**
     * Creates an account.
     *
     * @param accountName    non-blank owner name
     * @param openingBalance zero or more, at most MAX_BALANCE, at most 2 decimals
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Account(String accountName, BigDecimal openingBalance) {
        if (accountName == null || accountName.isBlank()) {
            throw new IllegalArgumentException("Account name must not be blank.");
        }
        requireValidMoneyFormat(openingBalance);
        if (openingBalance.signum() < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative.");
        }
        if (openingBalance.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException("Opening balance exceeds the maximum allowed.");
        }

        this.accountName = accountName.trim();
        this.balance = openingBalance.setScale(MONEY_SCALE);
    }

    public String getAccountName() {
        return accountName;
    }

    /** BigDecimal is immutable, so returning it does not expose internal state. */
    public BigDecimal getBalance() {
        return balance;
    }

    /**
     * Adds money to the account.
     *
     * @throws IllegalArgumentException if the amount is null, not positive,
     *                                  has more than 2 decimals, or would push the
     *                                  balance above MAX_BALANCE
     */
    public void deposit(BigDecimal amount) {
        BigDecimal validAmount = toValidAmount(amount);
        BigDecimal newBalance = balance.add(validAmount);
        if (newBalance.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException("Deposit would exceed the maximum balance.");
        }
        balance = newBalance;
    }

    /**
     * Removes money from the account.
     *
     * @throws IllegalArgumentException   if the amount is null, not positive,
     *                                    or has more than 2 decimals
     * @throws InsufficientFundsException if the amount is larger than the balance
     */
    public void withdraw(BigDecimal amount) {
        BigDecimal validAmount = toValidAmount(amount);
        if (validAmount.compareTo(balance) > 0) {
            throw new InsufficientFundsException("Insufficient balance.");
        }
        balance = balance.subtract(validAmount);
    }

    // ---------- private helpers ----------

    /** Validates a transaction amount and returns it with exactly 2 decimals (no rounding occurs). */
    private static BigDecimal toValidAmount(BigDecimal amount) {
        requireValidMoneyFormat(amount);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        return amount.setScale(MONEY_SCALE);
    }

    private static void requireValidMoneyFormat(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount is required.");
        }
        if (amount.stripTrailingZeros().scale() > MONEY_SCALE) {
            throw new IllegalArgumentException("Amount cannot have more than 2 decimal places.");
        }
    }
}
