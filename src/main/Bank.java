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

    private void validateCustomer(Customer customer) {
        if (customer == null || customers.get(customer.getUsername()) != customer) {
            throw new IllegalArgumentException("Customer not found.");
        }
    }

    public BankAccount getAccount(Customer customer, String accountId) {
        validateCustomer(customer);
        if (!customer.ownsAccount(accountId)) {
            throw new IllegalArgumentException("This account does not belong to the customer.");
        }

        BankAccount account = bankAccounts.get(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }
        return account;
    }

    public double getCombinedBalance(Customer customer) {
        validateCustomer(customer);
        double total = 0;

        for (String accountId : customer.getAccountIds()) {
            BankAccount account = getAccount(customer, accountId);
            total += account.getBalance();
        }

        return total;
    }

    public List<String> getAccountIds() {
        return new ArrayList<>(bankAccounts.keySet());
    }

    public double transferForCustomer(Customer sender, String sourceId, Customer recipient, String destinationId, double amount) {
        BankAccount source = getAccount(sender, sourceId);
        BankAccount destination = getAccount(recipient, destinationId);
        source.transfer(destination, amount);
        return source.getBalance();
    }

    public void closeAccount(Customer customer, String accountId) {
        BankAccount account = getAccount(customer, accountId);

        if (account.getBalance() != 0) {
            throw new IllegalArgumentException("Account must have a zero balance to close.");
        }

        bankAccounts.remove(accountId);
        customer.removeAccount(accountId);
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

    // Returns every registered customer, in the order they registered.
    public List<Customer> getCustomers() {
        return new ArrayList<>(customers.values());
    }

    public Customer getCustomer(String username) {
        Customer customer = customers.get(username);

        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        return customer;
    }
}
