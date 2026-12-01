import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Console user interface for the banking system.
 * All money rules live in {@link Account}; this class only reads input and prints output.
 *
 * Fixes findings 3, 8, 9, 12, 13, 15, 16 from CODE_REVIEW.md.
 */
public class BankingSystem {

    private static final int OPTION_DISPLAY = 1;
    private static final int OPTION_DEPOSIT = 2;
    private static final int OPTION_WITHDRAW = 3;
    private static final int OPTION_EXIT = 4;

    public static void main(String[] args) {
        // Demo data only. A real system would load accounts from secure storage.
        Account account = new Account("John", new BigDecimal("1000.00"));

        try (Scanner scanner = new Scanner(System.in)) {
            run(scanner, account);
        }
    }

    /** Main menu loop. Package-private so it can be tested. */
    static void run(Scanner scanner, Account account) {
        int choice = 0;
        try {
            do {
                printMenu();
                choice = readChoice(scanner);

                switch (choice) {
                    case OPTION_DISPLAY:
                        displayAccount(account);
                        break;
                    case OPTION_DEPOSIT:
                        handleDeposit(scanner, account);
                        break;
                    case OPTION_WITHDRAW:
                        handleWithdraw(scanner, account);
                        break;
                    case OPTION_EXIT:
                        System.out.println("Thank you for banking!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter a number from 1 to 4.");
                }
            } while (choice != OPTION_EXIT);
        } catch (NoSuchElementException e) {
            // Input stream ended (Ctrl+D / Ctrl+Z or piped input ran out).
            System.out.println("\nInput ended. Exiting.");
        }
    }

    // ---------- menu actions ----------

    private static void handleDeposit(Scanner scanner, Account account) {
        BigDecimal amount = readAmount(scanner);
        try {
            account.deposit(amount);
            System.out.println("Deposit successful!");
            System.out.println("New Balance: " + formatMoney(account.getBalance()));
        } catch (IllegalArgumentException e) {
            System.out.println("Deposit failed: " + e.getMessage());
        }
    }

    private static void handleWithdraw(Scanner scanner, Account account) {
        BigDecimal amount = readAmount(scanner);
        try {
            account.withdraw(amount);
            System.out.println("Withdrawal successful!");
            System.out.println("New Balance: " + formatMoney(account.getBalance()));
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }
    }

    private static void displayAccount(Account account) {
        System.out.println("Account Name: " + account.getAccountName());
        System.out.println("Balance: " + formatMoney(account.getBalance()));
    }

    private static void printMenu() {
        System.out.println("\n===== BANKING SYSTEM =====");
        System.out.println(OPTION_DISPLAY + ". Display Account");
        System.out.println(OPTION_DEPOSIT + ". Deposit");
        System.out.println(OPTION_WITHDRAW + ". Withdraw");
        System.out.println(OPTION_EXIT + ". Exit");
    }

    // ---------- safe input helpers ----------

    /** Reads whole lines, so bad input never gets stuck in the scanner buffer. */
    private static int readChoice(Scanner scanner) {
        while (true) {
            System.out.print("Enter choice: ");
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number from 1 to 4.");
            }
        }
    }

    /**
     * Keeps asking until the text can be parsed as a number.
     * BigDecimal rejects "NaN" and "Infinity"; the sign and size rules are enforced by Account.
     */
    private static BigDecimal readAmount(Scanner scanner) {
        while (true) {
            System.out.print("Enter amount: ");
            String line = scanner.nextLine().trim();
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a number such as 250.75.");
            }
        }
    }

    private static String formatMoney(BigDecimal amount) {
        return amount.toPlainString();
    }
}
