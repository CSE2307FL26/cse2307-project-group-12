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
        System.out.println("4. Freeze a customer's account");
        System.out.println("5. Unfreeze a customer's account");
        System.out.println("6. Back");
        System.out.println("7. Exit the app");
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
            case 4:
                performFreezeAccount();
                break;
            case 5:
                performUnfreezeAccount();
                break;
        }
    }

    private BankAccount selectAccount() {
        List<Customer> customers = bank.getCustomers();
        if (customers.isEmpty()) {
            System.out.println("There are no registered customers.");
            return null;
        }
        Customer customer = selectCustomer(customers, "Select a customer:");
        if (customer == null) {
            return null;
        }
        String accountId = selectAccountId(customer.getAccountIds());
        return accountId == null ? null : bank.getAccount(customer, accountId);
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

    public void performFreezeAccount() {
        BankAccount account = selectAccount();
        if (account == null) {
            return;
        }
        try {
            account.freeze();
            System.out.println("Account frozen. Deposits, withdrawals, and transfers are now blocked.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performUnfreezeAccount() {
        BankAccount account = selectAccount();
        if (account == null) {
            return;
        }
        try {
            account.unfreeze();
            System.out.println("Account unfrozen. Normal banking is restored.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void performViewAllCustomers() {
        List<Customer> customers = bank.getCustomers();
        if (customers.isEmpty()) {
            System.out.println("There are no registered customers.");
            return;
        }

        System.out.println("Registered customers:");
        for (Customer customer : customers) {
            System.out.println(customer.getUsername());
            List<String> accountIds = customer.getAccountIds();
            if (accountIds.isEmpty()) {
                System.out.println("   (no accounts)");
            } else {
                displayAccounts(accountIds, customer);
            }
        }
    }

    @Override
    public MenuResult run() {
        while (true) {
            displayOptions();
            int selection = getUserSelection(7);
            if (selection == 6) {
                return MenuResult.BACK;
            }
            if (selection == 7) {
                return MenuResult.EXIT;
            }
            processInput(selection);
        }
    }
}