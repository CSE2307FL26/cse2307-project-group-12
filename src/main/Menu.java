package main;

import java.util.List;
import java.util.Scanner;

public abstract class Menu {
    public enum MenuResult {
        BACK,
        EXIT
    }

    
    protected final Bank bank;
    protected final Scanner keyboardInput;

    protected Menu(Bank bank, Scanner keyboardInput) {
        this.bank = bank;
        this.keyboardInput = keyboardInput;
    }

    public abstract MenuResult run();

    protected int getUserSelection(int max) {
        return getUserSelection(keyboardInput, max);
    }

    protected static int getUserSelection(Scanner keyboardInput, int max) {
        int selection = -1;
        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            if (keyboardInput.hasNextInt()) {
                selection = keyboardInput.nextInt();
            } else {
                keyboardInput.next();
                System.out.println("Please enter a whole number.");
            }
        }
        return selection;
    }

    protected boolean hasNumericAmount(String action) {
        System.out.print("Please enter the amount to " + action + ": ");
        if (keyboardInput.hasNextDouble()) {
            return true;
        }
        keyboardInput.next();
        System.out.println("Invalid amount. Expected a number.");
        return false;
    }

    protected String accountLabel(String accountId) {
        return accountId;
    }

    protected void displayAccounts(List<String> accountIds, Customer balanceOwner) {
        for (int i = 0; i < accountIds.size(); i++) {
            String accountId = accountIds.get(i);
            if (balanceOwner != null) {
                BankAccount account = bank.getAccount(balanceOwner, accountId);
                String status = account.isFrozen() ? " [FROZEN]" : "";
                System.out.printf("%d. %s - Balance: %.2f%s%n", i + 1, accountLabel(accountId), account.getBalance(), status);
            } else {
                System.out.printf("%d. %s%n", i + 1, accountLabel(accountId));
            }
        }
    }

    protected Customer selectCustomer(List<Customer> customers, String prompt) {
        System.out.println(prompt);
        for (int i = 0; i < customers.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, customers.get(i).getUsername());
        }
        int cancelOption = customers.size() + 1;
        System.out.println(cancelOption + ". Cancel");
        int choice = getUserSelection(cancelOption);
        return choice == cancelOption ? null : customers.get(choice - 1);
    }

    protected String selectAccountId(List<String> accountIds) {
        if (accountIds.isEmpty()) {
            System.out.println("There are no accounts available.");
            return null;
        }

        System.out.println("Select an account:");
        displayAccounts(accountIds, null);
        int cancelOption = accountIds.size() + 1;
        System.out.println(cancelOption + ". Cancel");
        int choice = getUserSelection(cancelOption);
        if (choice == cancelOption) {
            return null;
        }
        return accountIds.get(choice - 1);
    }
}
