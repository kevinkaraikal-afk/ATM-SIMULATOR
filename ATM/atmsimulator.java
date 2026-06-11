package com.atm;

import java.util.Scanner;

public class ATMSimulator {

    private static final Scanner sc = new Scanner(System.in);
    private static final ATM atm = new ATM();

    public static void main(String[] args) {
        seedAccounts();
        System.out.println("\n========================================");
        System.out.println("         Welcome to JavaBank ATM        ");
        System.out.println("========================================");

        while (true) {
            System.out.println("\nPlease insert your card.");
            System.out.print("  Enter Account Number (or 'quit'): ");
            String accNo = sc.nextLine().trim();

            if (accNo.equalsIgnoreCase("quit")) {
                System.out.println("\n  Thank you for using JavaBank ATM. Goodbye!\n");
                break;
            }

            if (!atm.insertCard(accNo)) {
                System.out.println("  Account not found.");
                continue;
            }

            if (authenticateUser()) {
                runSession();
            }

            atm.ejectCard();
        }
    }

    private static boolean authenticateUser() {
        Account acc = atm.getCurrentAccount();
        System.out.println("\n  Hello! Please enter your PIN.");
        for (int i = 3; i > 0; i--) {
            System.out.print("  PIN: ");
            String pin = sc.nextLine().trim();
            if (atm.verifyPin(pin)) {
                System.out.printf("%n  Welcome, %s!%n", acc.getHolderName());
                return true;
            }
            if (acc.isBlocked()) return false;
            System.out.printf("  Incorrect PIN. %d attempt(s) remaining.%n",
                    acc.getRemainingAttempts());
        }
        return false;
    }

    private static void runSession() {
        boolean running = true;
        while (running && atm.isSessionActive()) {
            printMenu();
            System.out.print("  Choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> checkBalance();
                case "2" -> withdraw();
                case "3" -> deposit();
                case "4" -> miniStatement();
                case "5" -> changePin();
                case "6" -> { running = false; System.out.println("\n  Card ejected. Thank you!\n"); }
                default  -> System.out.println("  Invalid option. Try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n----------------------------------------");
        System.out.println("  1. Balance Enquiry");
        System.out.println("  2. Withdraw Cash");
        System.out.println("  3. Deposit Cash");
        System.out.println("  4. Mini Statement");
        System.out.println("  5. Change PIN");
        System.out.println("  6. Exit");
        System.out.println("----------------------------------------");
    }

    private static void checkBalance() {
        System.out.printf("%n  Available Balance: Rs. %.2f%n",
                atm.getCurrentAccount().getBalance());
    }

    private static void withdraw() {
        System.out.print("\n  Enter amount to withdraw: Rs. ");
        double amount = readDouble();
        if (amount <= 0) { System.out.println("  Invalid amount."); return; }
        Account acc = atm.getCurrentAccount();
        if (amount > acc.getBalance()) {
            System.out.println("  Insufficient balance.");
            return;
        }
        if (acc.withdraw(amount)) {
            System.out.printf("  Please collect Rs. %.2f%n", amount);
            System.out.printf("  Remaining Balance: Rs. %.2f%n", acc.getBalance());
        }
    }

    private static void deposit() {
        System.out.print("\n  Enter amount to deposit: Rs. ");
        double amount = readDouble();
        if (amount <= 0) { System.out.println("  Invalid amount."); return; }
        atm.getCurrentAccount().deposit(amount);
        System.out.printf("  Rs. %.2f deposited successfully.%n", amount);
        System.out.printf("  New Balance: Rs. %.2f%n", atm.getCurrentAccount().getBalance());
    }

    private static void miniStatement() {
        System.out.println("\n  ---- Last 5 Transactions ----");
        boolean any = false;
        for (String txn : atm.getCurrentAccount().getMiniStatement()) {
            System.out.println("  " + txn);
            any = true;
        }
        if (!any) System.out.println("  No transactions yet.");
    }

    private static void changePin() {
        System.out.print("\n  Current PIN: ");
        String oldPin = sc.nextLine().trim();
        System.out.print("  New PIN    : ");
        String newPin = sc.nextLine().trim();
        System.out.print("  Confirm PIN: ");
        String confirm = sc.nextLine().trim();
        if (!newPin.equals(confirm)) {
            System.out.println("  PINs do not match."); return;
        }
        if (newPin.length() < 4) {
            System.out.println("  PIN must be at least 4 digits."); return;
        }
        if (atm.getCurrentAccount().changePin(oldPin, newPin)) {
            System.out.println("  PIN changed successfully!");
        } else {
            System.out.println("  Incorrect current PIN.");
        }
    }

    private static double readDouble() {
        try { return Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private static void seedAccounts() {
        atm.addAccount(new Account("1001", "Arun Kumar",   "1234", 25000.00));
        atm.addAccount(new Account("1002", "Priya Sharma", "5678", 50000.00));
        atm.addAccount(new Account("1003", "Raj Patel",    "9999", 15000.00));
    }
}