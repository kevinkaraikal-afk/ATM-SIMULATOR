package com.atm;

import java.util.HashMap;
import java.util.Map;

public class ATM {
    private final Map<String, Account> accounts = new HashMap<>();
    private Account currentAccount;
    private boolean sessionActive;

    public void addAccount(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    public boolean insertCard(String accountNumber) {
        currentAccount = accounts.get(accountNumber);
        if (currentAccount == null) return false;
        if (currentAccount.isBlocked()) {
            System.out.println("  Your card is blocked. Please contact the bank.");
            return false;
        }
        return true;
    }

    public boolean verifyPin(String pin) {
        if (currentAccount == null) return false;
        boolean ok = currentAccount.verifyPin(pin);
        if (!ok && currentAccount.isBlocked()) {
            System.out.println("  Card blocked after " + 3 + " wrong attempts.");
            ejectCard();
        }
        if (ok) sessionActive = true;
        return ok;
    }

    public void ejectCard() {
        currentAccount = null;
        sessionActive = false;
    }

    public boolean isSessionActive() { return sessionActive; }
    public Account getCurrentAccount() { return currentAccount; }
}