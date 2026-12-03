
package main;

import java.util.List;
import java.util.Scanner;

// Shared banking actions for the customer menu.
public abstract class CustomerBankingMenu extends Menu {
    protected String selectedAccountId;
    protected Customer loggedInCustomer;

    protected CustomerBankingMenu(Bank bank, Scanner keyboardInput) {
        super(bank, keyboardInput);
    }

    public void performViewAccounts() {
        if (loggedInCustomer == null) {
            System.out.println("Please log in to view your accounts.");
            return;
        }

        List<String> accountIds = loggedInCustomer.getAccountIds();
        System.out.println("Accounts for " + loggedInCustomer.getUsername() + ":");
        if (accountIds.isEmpty()) {
            System.out.println("You do not have any bank accounts yet.");
            return;
        }

        displayAccounts(accountIds, loggedInCustomer);
    }

    public void performViewAccountCount() {
        if (loggedInCustomer == null) {
            System.out.println("Please log in first.");
            return;
        }

        int count = loggedInCustomer.getAccountIds().size();
        System.out.println("Total number of bank accounts: " + count);
    }

    public void performCheckBalance() {
        BankAccount account = bank.getAccount(loggedInCustomer, selectedAccountId);
        System.out.printf("Current balance: %.2f%n", account.getBalance());
    }

    public void performDeposit() {
        double depositAmount = -1;
        while (depositAmount <= 0) {
            if (!hasNumericAmount("deposit")) {
                return;
            }
            depositAmount = keyboardInput.nextDouble();
        }
        try {
            BankAccount account = bank.getAccount(loggedInCustomer, selectedAccountId);
            account.deposit(depositAmount);
            System.out.printf("New balance: %.2f%n", account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Deposit failed: " + e.getMessage());
        }
    }

    public void performWithdrawal() {
        double withdrawAmount = -1;
        while (withdrawAmount <= 0) {
            if (!hasNumericAmount("withdraw")) {
                return;
            }
            withdrawAmount = keyboardInput.nextDouble();
        }
        try {
            BankAccount account = bank.getAccount(loggedInCustomer, selectedAccountId);
            account.withdraw(withdrawAmount);
            System.out.printf("New balance: %.2f%n", account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }
    }

    public void performTransfer() {
        Customer recipient = selectTransferRecipient();
        if (recipient == null) {
            return;
        }
        List<String> destinationIds = recipient.getAccountIds();
        destinationIds.remove(selectedAccountId);
        String destinationId = selectAccountId(destinationIds);
        if (destinationId == null || !hasNumericAmount("transfer")) {
            return;
        }
        try {
            double amount = keyboardInput.nextDouble();
            double balance = bank.transferForCustomer(loggedInCustomer, selectedAccountId, recipient, destinationId, amount);
            System.out.printf("Transfer successful! New balance: %.2f%n", balance);
        } catch (IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    private Customer selectTransferRecipient() {
        while (true) {
            System.out.println("1. Between my accounts");
            System.out.println("2. To another customer");
            System.out.println("3. Cancel");
            int choice = getUserSelection(3);
            if (choice == 3) {
                return null;
            }
            if (choice == 2) {
                return selectOtherCustomer();
            }
            if (loggedInCustomer.getAccountIds().size() > 1) {
                return loggedInCustomer;
            }
            System.out.println("You need another account to transfer to.");
        }
    }

    private Customer selectOtherCustomer() {
        List<Customer> recipients = bank.getCustomers();
        recipients.remove(loggedInCustomer);
        if (recipients.isEmpty()) {
            System.out.println("There are no other registered customers.");
            return null;
        }
        while (true) {
            Customer recipient = selectCustomer(recipients, "Select a recipient:");
            if (recipient == null) {
                return null;
            }
            if (!recipient.getAccountIds().isEmpty()) {
                return recipient;
            }
            System.out.println("This customer has no accounts.");
        }
    }

    public void performCloseAccount() {
        try {
            bank.closeAccount(loggedInCustomer, selectedAccountId);
            selectedAccountId = null;
            System.out.println("Account closed successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not close account: " + e.getMessage());
        }
    }

    public void performViewTransactionCount() {
        try {
            BankAccount account = bank.getAccount(loggedInCustomer, selectedAccountId);
            int count = account.getTransactionHistory().size();
            System.out.println("Total number of transactions for " + selectedAccountId + ": " + count);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not load transaction count: " + e.getMessage());
        }
    }

    public void performViewTransactionHistory() {
        try {
            List<String> history = bank.getAccount(loggedInCustomer, selectedAccountId).getTransactionHistory();
            if (history.isEmpty()) {
                System.out.println("No transactions yet for " + selectedAccountId + ".");
                return;
            }
            System.out.println("Transaction history for " + selectedAccountId + ":");
            for (int i = 0; i < history.size(); i++) {
                System.out.println((i + 1) + ". " + history.get(i));
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Could not load transaction history: " + e.getMessage());
        }
    }

    public void performCreateAccount() {
        try {
            String newAccountId = bank.createAccountForCustomer(loggedInCustomer.getUsername());
            System.out.println("New account created: " + newAccountId);
            System.out.println("Use \"Choose another account\" to switch to it.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not create account: " + e.getMessage());
        }
    }
}
