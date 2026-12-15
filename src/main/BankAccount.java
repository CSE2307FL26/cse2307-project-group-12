package main;

import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private String accountId;
    private double balance;
    private List<String> transactionHistory;
    private boolean frozen;

    public BankAccount() {
        this.balance = 0;
        this.transactionHistory = new ArrayList<>();
        this.frozen = false;
    }

    void assignAccountId(String accountId) {
        if (accountId == null || accountId.isEmpty()) {
            throw new IllegalArgumentException("Account ID cannot be empty.");
        }

        if (this.accountId != null && !this.accountId.equals(accountId)) {
            throw new IllegalArgumentException("Account already has a different ID.");
        }
        this.accountId = accountId;
    }

    public void deposit(double amount) {
        deposit(amount, "Deposit");
    }

    private void deposit(double amount, String transactionType) {
        checkNotFrozen();
        if(amount > 0) {
            this.balance += amount;
            recordTransaction(transactionType, amount);
        } else {
            throw new IllegalArgumentException();
        }
    }

    public void withdraw(double amount) {
        withdraw(amount, "Withdrawal");
    }

    private void withdraw(double amount, String transactionType) {
        checkNotFrozen();
        if(amount > 0 && amount <= this.balance) {
            this.balance -= amount;
            recordTransaction(transactionType, amount);
        } else {
            throw new IllegalArgumentException("Invalid withdrawal amount. Withdrawals must be positive and cannot exceed the current balance.");
        }
    }

    public double getBalance() {
        return this.balance;
    }

    // Transfer money to another account
    public void transfer(BankAccount otherAccount, double amount) {
        if (otherAccount == null) {
            throw new IllegalArgumentException("Account does not exist.");
        }

        if (otherAccount == this) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }

        // Check both sides up front so a transfer never half-completes.
        this.checkNotFrozen();
        if (otherAccount.isFrozen()) {
            throw new IllegalArgumentException("The receiving account is frozen and cannot accept transfers.");
        }

        String outgoing = otherAccount.accountId == null ? "Transfer out" : "Transfer to " + otherAccount.accountId;
        String incoming = accountId == null ? "Transfer in" : "Transfer from " + accountId;
        this.withdraw(amount, outgoing);
        otherAccount.deposit(amount, incoming);
    }

    public void chargeFee(double amount) {
        if(amount > 0) {
            this.balance -= amount;
            recordTransaction("Fee", amount);
        } else {
            throw new IllegalArgumentException("Invalid fee amount. Fee must be a positive amount");
        }

    }

    public void interestPayment(double amount) {
        if (amount > 0) {
            this.balance += amount;
            recordTransaction("Interest", amount);
        } else {
            throw new IllegalArgumentException("Interest payment must be positive.");
        }
    }

    // Freezing blocks deposits, withdrawals, and transfers until the account is unfrozen.
    public void freeze() {
        if (frozen) {
            throw new IllegalArgumentException("Account is already frozen.");
        }
        frozen = true;
    }

    public void unfreeze() {
        if (!frozen) {
            throw new IllegalArgumentException("Account is not frozen.");
        }
        frozen = false;
    }

    public boolean isFrozen() {
        return frozen;
    }

    private void checkNotFrozen() {
        if (frozen) {
            throw new IllegalArgumentException("This account is frozen. Deposits, withdrawals, and transfers are not allowed.");
        }
    }

    // Returns a copy so the history can only be changed through transactions on the account
    public List<String> getTransactionHistory() {
        return new ArrayList<>(this.transactionHistory);
    }

    private void recordTransaction(String type, double amount) {
        this.transactionHistory.add(String.format("%s: %.2f | Balance: %.2f", type, amount, this.balance));
    }
}