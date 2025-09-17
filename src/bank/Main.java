package bank;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Bank Application Menu ===");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Check Balance");
            System.out.println("6. Account Details");
            System.out.println("7. Transaction History");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    System.out.print("Enter Account Number: ");
                    int accountNumber = sc.nextInt();
                    System.out.print("Enter Owner Name: ");
                    String owner = sc.next();
                    System.out.print("Enter Initial Balance: ");
                    double balance = sc.nextDouble();
                    bank.createAccount(accountNumber, owner, balance);
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");
                    int accDeposit = sc.nextInt();
                    System.out.print("Enter Amount to Deposit: ");
                    double depAmount = sc.nextDouble();
                    bank.deposit(accDeposit, depAmount);
                    break;

                case 3:
                    System.out.print("Enter Account Number: ");
                    int accWithdraw = sc.nextInt();
                    System.out.print("Enter Amount to Withdraw: ");
                    double withAmount = sc.nextDouble();
                    bank.withdraw(accWithdraw, withAmount);
                    break;

                case 4:
                    System.out.print("Enter From Account Number: ");
                    int fromAcc = sc.nextInt();
                    System.out.print("Enter To Account Number: ");
                    int toAcc = sc.nextInt();
                    System.out.print("Enter Amount to Transfer: ");
                    double transAmount = sc.nextDouble();
                    bank.transfer(fromAcc, toAcc, transAmount);
                    break;

                case 5:
                    System.out.print("Enter Account Number: ");
                    int accBalance = sc.nextInt();
                    bank.checkBalance(accBalance);
                    break;

                case 6:
                    System.out.print("Enter Account Number: ");
                    int accDetails = sc.nextInt();
                    bank.getAccountDetails(accDetails);
                    break;

                case 7:
                    System.out.print("Enter Account Number: ");
                    int accHistory = sc.nextInt();
                    bank.getTransactionHistory(accHistory);
                    break;

                case 8:
                    System.out.println("👋 Thank you for using the Bank App!");
                    sc.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("⚠️ Invalid choice! Please try again.");
            }
        }
    }
}
