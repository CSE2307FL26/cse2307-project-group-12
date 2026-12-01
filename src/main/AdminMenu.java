package main;

import java.util.List;
import java.util.Scanner;

public class AdminMenu extends Menu {
    
    public AdminMenu(Bank bank, Scanner keyboardInput) {
        super(bank, keyboardInput);
    }

    public void displayOptions() {
        System.out.println("1. Collect a fee");
        System.out.println("2. Add an interest payment");
        System.out.println("3. View all customers and their accounts");

        System.out.println("4. Exit the app");
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1:
                performChargeFee();
                break;
            case 2:
                performInterestPayment();
                break;
            case 3:
                performViewAllCustomers();
                break;
        }
    }

    private BankAccount selectAccount() {
        String accountId = selectAccountId(bank.getAccountIds());
        return accountId == null ? null : bank.getAccount(accountId);
    }

    public void performChargeFee() {
        BankAccount account = selectAccount();
        if (account == null) {
            return;
        }
        if (!hasNumericAmount("charge as a fee")) {
            return;
        }
        try {
            double fee = keyboardInput.nextDouble();
            account.chargeFee(fee);
            System.out.printf("New balance: %.2f%n", account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performInterestPayment() {
        BankAccount account = selectAccount();
        if (account == null) {
            return;
        }
        if (!hasNumericAmount("pay as interest")) {
            return;
        }
        try {
            double amount = keyboardInput.nextDouble();
            account.interestPayment(amount);
            System.out.printf("New balance: %.2f%n", account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // Lists every registered customer along with each of their accounts and balances.
    public void performViewAllCustomers() {
        List<Customer> customers = bank.getCustomers();
        if (customers.isEmpty()) {
            System.out.println("There are no registered customers.");
            return;
        }

        System.out.println("Registered customers:");
        for (int i = 0; i < customers.size(); i++) {
            Customer customer = customers.get(i);
            System.out.println((i + 1) + ". " + customer.getUsername());

            List<String> accountIds = customer.getAccountIds();
            if (accountIds.isEmpty()) {
                System.out.println("   (no accounts)");
            }
            for (String accountId : accountIds) {
                double balance = bank.getAccount(accountId).getBalance();
                System.out.printf("   - %s: %.2f%n", accountId, balance);
            }
        }
    }

    @Override
    public MenuResult run() {
        int selection = -1;
        while (selection != 4) {
            displayOptions();
            selection = getUserSelection(4);
            processInput(selection);
        }
        return MenuResult.EXIT;
    }
}