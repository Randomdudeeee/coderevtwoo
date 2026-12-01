import java.util.Scanner;

public class BankingSystem {

    static String accountName = "John";
    static double balance = 1000;

    public static void deposit(double a) {

        balance = balance + a;

        System.out.println("Deposit successful!");
        System.out.println("New Balance: " + balance);
    }

    public static void withdraw(double a) {

        if (a <= balance) {

            balance = balance - a;

            System.out.println("Withdrawal successful!");
            System.out.println("New Balance: " + balance);

        } else {
            System.out.println("Insufficient balance.");
        }
    }

    public static void display() {

        System.out.println("Account Name: " + accountName);
        System.out.println("Balance: " + balance);
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int choice = 0;

        do {

            System.out.println("\n===== BANKING SYSTEM =====");
            System.out.println("1. Display Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Exit");

            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            if (choice == 1) {

                display();

            } else if (choice == 2) {

                System.out.print("Enter amount: ");
                double amount = sc.nextDouble();

                deposit(amount);

            } else if (choice == 3) {

                System.out.print("Enter amount: ");
                double amount = sc.nextDouble();

                withdraw(amount);

            } else if (choice == 4) {

                System.out.println("Thank you for banking!");

            } else {

                System.out.println("Invalid choice.");
            }

        } while (choice != 4);

    }
}