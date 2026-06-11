package com.atm;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

public class Account {
    private final String accountNumber;
    private final String holderName;
    private String pin;
    private double balance;
    private int failedAttempts;
    private boolean blocked;
    private final Deque<String> transactions = new ArrayDeque<>();

    private static final int MAX_FAILED = 3;
    private static final int MAX_HISTORY = 5;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    public Account(String accountNumber, String holderName, String pin, double initialBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = initialBalance;
    }

    public boolean verifyPin(String enteredPin) {
        if (blocked) return false;
        if (pin.equals(enteredPin)) {
            failedAttempts = 0;
            return true;
        }
        failedAttempts++;
        if (failedAttempts >= MAX_FAILED) blocked = true;
        return false;
    }

    public boolean changePin(String oldPin, String newPin) {
        if (!pin.equals(oldPin)) return false;
        pin = newPin;
        addTransaction("PIN changed");
        return true;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        addTransaction(String.format("Withdrawal  - Rs.%.2f  |  Bal: Rs.%.2f", amount, balance));
        return true;
    }

    public void deposit(double amount) {
        if (amount <= 0) return;
        balance += amount;
        addTransaction(String.format("Deposit     + Rs.%.2f  |  Bal: Rs.%.2f", amount, balance));
    }

    private void addTransaction(String desc) {
        String entry = LocalDateTime.now().format(FMT) + "  " + desc;
        if (transactions.size() == MAX_HISTORY) transactions.removeLast();
        transactions.addFirst(entry);
    }

    // Getters
    public String getAccountNumber() { return accountNumber; }
    public String getHolderName()    { return holderName; }
    public double getBalance()       { return balance; }
    public boolean isBlocked()       { return blocked; }
    public int getRemainingAttempts(){ return MAX_FAILED - failedAttempts; }
    public Iterable<String> getMiniStatement() { return transactions; }
}