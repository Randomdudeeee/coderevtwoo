import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the console menu using simulated keyboard input (T9-T12, T15, T16 in CODE_REVIEW.md). */
class BankingSystemTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("John", new BigDecimal("1000.00"));
    }

    /** Runs the menu with the given typed lines and returns everything it printed. */
    private String runMenu(String typedInput) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            BankingSystem.run(new Scanner(typedInput), account);
        } finally {
            System.setOut(originalOut);
        }
        return captured.toString();
    }

    @Test
    void t9_nonNumericMenuChoiceShowsMessageAndContinues() {
        String output = runMenu("abc\n4\n");
        assertTrue(output.contains("Invalid input"));
        assertTrue(output.contains("Thank you for banking!"));
    }

    @Test
    void t10_nonNumericAmountIsReaskedAndDoesNotCrash() {
        String output = runMenu("2\nten\n100\n4\n");
        assertTrue(output.contains("Invalid amount"));
        assertEquals(new BigDecimal("1100.00"), account.getBalance());
    }

    @Test
    void t11_nanAndInfinityAreRejected() {
        String output = runMenu("2\nNaN\nInfinity\n50\n4\n");
        assertTrue(output.contains("Invalid amount"));
        assertEquals(new BigDecimal("1050.00"), account.getBalance());
    }

    @Test
    void t12_invalidMenuNumberShowsInvalidChoice() {
        String output = runMenu("9\n4\n");
        assertTrue(output.contains("Invalid choice"));
    }

    @Test
    void t15_endOfInputExitsGracefully() {
        String output = runMenu("");
        assertTrue(output.contains("Input ended"));
    }

    @Test
    void t16_exitOptionStopsTheProgram() {
        String output = runMenu("4\n");
        assertTrue(output.contains("Thank you for banking!"));
    }

    @Test
    void negativeDepositThroughMenuIsRejectedAndBalanceUnchanged() {
        String output = runMenu("2\n-500\n4\n");
        assertTrue(output.contains("Deposit failed"));
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    void negativeWithdrawalThroughMenuIsRejectedAndBalanceUnchanged() {
        String output = runMenu("3\n-500\n4\n");
        assertTrue(output.contains("Withdrawal failed"));
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    void overdrawThroughMenuShowsInsufficientBalance() {
        String output = runMenu("3\n5000\n4\n");
        assertTrue(output.contains("Insufficient balance"));
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    void balanceIsPrintedWithTwoDecimals() {
        String output = runMenu("1\n4\n");
        assertTrue(output.contains("Balance: 1000.00"));
        assertFalse(output.contains("1000.0\n"));
    }
}
