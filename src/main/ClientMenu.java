
package main;

import java.util.List;
import java.util.Scanner;

public class ClientMenu extends Menu {
    private String selectedAccountId;
    private Customer loggedInCustomer;

    public ClientMenu(Bank bank, Scanner keyboardInput) {
        super(bank, keyboardInput);
    }

    public void performRegistration() {
        // Clear the newline left by the menu selection.
        keyboardInput.nextLine();

        String username = "";

        while (username.isEmpty()) {
            System.out.print("Enter a username: ");
            String enteredUsername = keyboardInput.nextLine();

            if (enteredUsername.trim().isEmpty()) {
                System.out.println("Username cannot be empty.");
            } else if (enteredUsername.contains(" ")) {
                System.out.println("Username cannot contain spaces.");
            } else {
                try {
                    bank.getCustomer(enteredUsername);
                    System.out.println("Username already exists. Try another.");
                } catch (IllegalArgumentException e) {
                    username = enteredUsername;
                }
            }
        }

        String password = "";

        while (password.isEmpty()) {
            password = readPassword();

            if (password.isEmpty()) {
                System.out.println("Password cannot be empty.");
            }
        }

        bank.registerCustomer(username, password);
        System.out.println("Registration successful!");
    }

    private String readPassword(String prompt) {
        System.out.print(prompt);
        if (System.console() != null && System.console().isTerminal()) {
            return new String(System.console().readPassword());
        }
        return keyboardInput.nextLine();
    }

    private String readPassword() {
        return readPassword("Enter a password: ");
    }

    public boolean performLogin() {
        loggedInCustomer = null;
        keyboardInput.nextLine();
        System.out.print("Enter a username (leave blank to cancel): ");
        String username = keyboardInput.nextLine();
        if (username.isEmpty()) {
            return false;
        }

        String password = readPassword();

        try {
            loggedInCustomer = bank.loginCustomer(username, password);
            System.out.println("Login successful!");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        return loggedInCustomer != null;
    }

    public void displayOptions() {
        System.out.println("Current selected account: " + selectedAccountId);
        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Close this account");
        System.out.println("4. Transfer money");
        System.out.println("5. View transaction history");
        System.out.println("6. Check your balance");
        System.out.println("7. Open a new account");
        System.out.println("8. Choose another account");
        System.out.println("9. View my accounts");
        System.out.println("10. Log out");
        System.out.println("11. Change password");
        System.out.println("12. View total number of accounts");
        System.out.println("13. Exit the app");
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1:
                performDeposit();
                break;
            case 2:
                performWithdrawal();
                break;
            case 3:
                performCloseAccount();
                break;
            case 4:
                performTransfer();
                break;
            case 5:
                performViewTransactionHistory();
                break;
            case 6:
                performCheckBalance();
                break;
            case 7:
                performCreateAccount();
                break;
            case 8:
                String accountId = selectAccountId(loggedInCustomer.getAccountIds());
                if (accountId != null) {
                    selectedAccountId = accountId;
                }
                break;
            case 9:
                performViewAccounts();
                break;
            case 11:
                performChangePassword();
                break;
            case 12:
                performViewAccountCount();
                break;
        }
    }

    public void performChangePassword() {
        if (loggedInCustomer == null) {
            System.out.println("Please log in first.");
            return;
        }

        keyboardInput.nextLine();

        String currentPassword = readPassword("Enter your current password: ");
        String newPassword = readPassword("Enter your new password: ");

        try {
            loggedInCustomer.changePassword(currentPassword, newPassword);
            System.out.println("Password changed successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Password change failed: " + e.getMessage());
        }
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

    private int handleNoAccountMenu() {
        System.out.println("There are no accounts available.");
        System.out.println("1. Open a new account");
        System.out.println("2. Log out");
        System.out.println("3. Change password");
        System.out.println("4. View total number of accounts");
        System.out.println("5. Exit the app");

        int choice = getUserSelection(5);

        if (choice == 1) {
            selectedAccountId = bank.createAccountForCustomer(loggedInCustomer.getUsername());
        } else if (choice == 3) {
            performChangePassword();
        } else if (choice == 4) {
            performViewAccountCount();
        }

        return choice;
    }

    @Override
    public MenuResult run() {
        while (true) {
            System.out.println("1. Register");
            System.out.println("2. Log in");
            System.out.println("3. Back");
            System.out.println("4. Exit the app");
            int selection = getUserSelection(4);
            switch (selection) {
                case 1:
                    performRegistration();
                    break;
                case 2:
                    if (performLogin()) {
                        MenuResult result = runBankingMenu();
                        loggedInCustomer = null;
                        selectedAccountId = null;
                        if (result == MenuResult.EXIT) {
                            return MenuResult.EXIT;
                        }
                        System.out.println("Logged out.");
                    }
                    break;
                case 3:
                    return MenuResult.BACK;
                case 4:
                    return MenuResult.EXIT;
            }
        }
    }

    private MenuResult runBankingMenu() {
        while (true) {
            if (selectedAccountId == null) {
                if (loggedInCustomer.getAccountIds().isEmpty()) {
                    int choice = handleNoAccountMenu();

                    if (choice == 5) {
                        return MenuResult.EXIT;
                    }

                    if (choice == 3 || choice == 4) {
                        continue;
                    }
                } else {
                    selectedAccountId = selectAccountId(loggedInCustomer.getAccountIds());
                }
                if (selectedAccountId == null) {
                    return MenuResult.BACK;
                }
            }
            displayOptions();
            int selection = getUserSelection(13);
            if (selection == 10) {
                return MenuResult.BACK;
            }
            if (selection == 13) {
                return MenuResult.EXIT;
            }
            processInput(selection);
        }
    }
}
