import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests for Account. Test IDs (T1, T2, ...) match CODE_REVIEW.md, Section 3. */
class AccountTest {

    private Account account;

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    @BeforeEach
    void setUp() {
        account = new Account("John", bd("1000.00"));
    }

    // ---------- valid transactions ----------

    @Test
    void t1_validDepositIncreasesBalance() {
        account.deposit(bd("500"));
        assertEquals(bd("1500.00"), account.getBalance());
    }

    @Test
    void t2_validWithdrawalDecreasesBalance() {
        account.withdraw(bd("300"));
        assertEquals(bd("700.00"), account.getBalance());
    }

    @Test
    void t3_withdrawExactBalanceLeavesZero() {
        account.withdraw(bd("1000"));
        assertEquals(bd("0.00"), account.getBalance());
    }

    // ---------- rejected transactions ----------

    @Test
    void t4_withdrawMoreThanBalanceIsRejectedAndBalanceUnchanged() {
        InsufficientFundsException ex =
                assertThrows(InsufficientFundsException.class, () -> account.withdraw(bd("1500")));
        assertEquals("Insufficient balance.", ex.getMessage());
        assertEquals(bd("1000.00"), account.getBalance());
    }

    @Test
    void t5_negativeDepositIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(bd("-100")));
        assertEquals(bd("1000.00"), account.getBalance());
    }

    @Test
    void t6_negativeWithdrawalIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(bd("-100")));
        assertEquals(bd("1000.00"), account.getBalance());
    }

    @Test
    void t7_zeroDepositIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(BigDecimal.ZERO));
        assertEquals(bd("1000.00"), account.getBalance());
    }

    @Test
    void t8_zeroWithdrawalIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(BigDecimal.ZERO));
        assertEquals(bd("1000.00"), account.getBalance());
    }

    @Test
    void nullAmountsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(null));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(null));
        assertEquals(bd("1000.00"), account.getBalance());
    }

    @Test
    void amountsWithMoreThanTwoDecimalsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(bd("10.005")));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(bd("0.001")));
        assertEquals(bd("1000.00"), account.getBalance());
    }

    @Test
    void trailingZerosBeyondTwoDecimalsAreAllowed() {
        account.deposit(bd("10.500"));
        assertEquals(bd("1010.50"), account.getBalance());
    }

    // ---------- precision and limits ----------

    @Test
    void t13_decimalAmountsAreExact() {
        account.deposit(bd("0.10"));
        account.deposit(bd("0.20"));
        assertEquals(bd("1000.30"), account.getBalance());
    }

    @Test
    void t14_depositAboveMaximumBalanceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(Account.MAX_BALANCE));
        assertEquals(bd("1000.00"), account.getBalance());
    }

    @Test
    void depositUpToExactlyTheMaximumIsAllowed() {
        account.deposit(Account.MAX_BALANCE.subtract(bd("1000.00")));
        assertEquals(Account.MAX_BALANCE, account.getBalance());
    }

    // ---------- construction ----------

    @Test
    void constructorRejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Account(null, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Account("  ", bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Account("John", null));
        assertThrows(IllegalArgumentException.class, () -> new Account("John", bd("-1")));
        assertThrows(IllegalArgumentException.class, () -> new Account("John", bd("1.234")));
        assertThrows(IllegalArgumentException.class,
                () -> new Account("John", Account.MAX_BALANCE.add(bd("0.01"))));
    }

    @Test
    void openingBalanceIsStoredWithTwoDecimals() {
        Account other = new Account("Mary", bd("50"));
        assertEquals(bd("50.00"), other.getBalance());
        assertEquals("Mary", other.getAccountName());
    }
}
