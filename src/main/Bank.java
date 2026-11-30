package main;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Bank {

    private Map<String, BankAccount> bankAccounts;
    private int nextAccountNumber;
    private Map<String, Customer> customers;

    public Bank() {
        this.bankAccounts = new LinkedHashMap<>();
        this.nextAccountNumber = 1;
        this.customers = new LinkedHashMap<>();
    }

    public void addAccount(String accountId, BankAccount account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }

        if (bankAccounts.containsKey(accountId)) {
            throw new IllegalArgumentException("Account ID already exists.");
        }

        account.assignAccountId(accountId);
        bankAccounts.put(accountId, account);
    }

    // Opens a new empty account and returns its generated ID (account1, account2, ...)
    public String createAccount() {
        String accountId = "account" + nextAccountNumber;
        while (bankAccounts.containsKey(accountId)) {
            nextAccountNumber++;
            accountId = "account" + nextAccountNumber;
        }
        nextAccountNumber++;

        addAccount(accountId, new BankAccount());
        return accountId;
    }

    // Opens a new account and associates it with a registered customer.
    public String createAccountForCustomer(String username) {
        Customer customer = getCustomer(username);

        String accountId = createAccount();

        customer.addAccount(accountId);

        return accountId;
    }

    public BankAccount getAccount(String accountId) {
        BankAccount account = bankAccounts.get(accountId);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        return account;
    }

    public List<String> getAccountIds() {
        return new ArrayList<>(bankAccounts.keySet());
    }

    public void closeAccount(String accountId) {
        BankAccount account = getAccount(accountId);

        if (account.getBalance() != 0) {
            throw new IllegalArgumentException("Account must have a zero balance to close.");
        }

        bankAccounts.remove(accountId);

        for (Customer customer : customers.values()) {
            customer.removeAccount(accountId);
        }
    }

    public void registerCustomer(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        if (customers.containsKey(username)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        customers.put(username, new Customer(username, password));
    }

    public Customer loginCustomer(String username, String password) {
        Customer customer = customers.get(username);

        if (customer == null || !customer.checkPassword(password)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        return customer;
    }

    public Customer getCustomer(String username) {
        Customer customer = customers.get(username);

        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        return customer;
    }

    // Returns only the account IDs that belong to the given customer.
    public List<String> getAccountIdsForCustomer(String username) {
        return getCustomer(username).getAccountIds();
    }

    // Returns the account only if the given customer owns it, so customers
    // cannot view or manage accounts that belong to someone else.
    public BankAccount getAccountForCustomer(String username, String accountId) {
        Customer customer = getCustomer(username);

        if (!customer.ownsAccount(accountId)) {
            throw new IllegalArgumentException("You do not have access to this account.");
        }

        return getAccount(accountId);
    }

    // Transfers money between two accounts that both belong to the given customer.
    public void transferForCustomer(String username, String sourceId, String destinationId, double amount) {
        BankAccount source = getAccountForCustomer(username, sourceId);
        BankAccount destination = getAccountForCustomer(username, destinationId);

        source.transfer(destination, amount);
    }

    // Closes an account only if the given customer owns it.
    public void closeAccountForCustomer(String username, String accountId) {
        getAccountForCustomer(username, accountId);
        closeAccount(accountId);
    }
}