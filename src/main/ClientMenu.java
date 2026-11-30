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

    private String readPassword() {
        System.out.print("Enter a password: ");
        if (System.console() != null && System.console().isTerminal()) {
            return new String(System.console().readPassword());
        }
        return keyboardInput.nextLine();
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
        System.out.println("Account: " + selectedAccountId);
        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Close this account");
        System.out.println("4. Transfer money");
        System.out.println("5. View transaction history");
        System.out.println("6. Check your balance");
        System.out.println("7. Open a new account");
        System.out.println("8. Choose another account");
        System.out.println("9. Log out");
        System.out.println("10. Exit the app");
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
                String accountId = selectAccountId(null);
                if (accountId != null) {
                    selectedAccountId = accountId;
                }
                break;
        }
    }

    public Customer getLoggedInCustomer() {
        return loggedInCustomer;
    }

    public String getSelectedAccountId() {
        return selectedAccountId;
    }

    // Ends the customer's session so the next person has to log in again.
    public void performLogout() {
        clearSession();
        System.out.println("You have been logged out.");
    }

    private void clearSession() {
        loggedInCustomer = null;
        selectedAccountId = null;
    }

    // Customers can only pick from accounts on their own profile.
    @Override
    protected List<String> getSelectableAccountIds() {
        return bank.getAccountIdsForCustomer(loggedInCustomer.getUsername());
    }

    private BankAccount getOwnedAccount(String accountId) {
        return bank.getAccountForCustomer(loggedInCustomer.getUsername(), accountId);
    }

    public void performCheckBalance() {
        BankAccount account = getOwnedAccount(selectedAccountId);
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
            BankAccount account = getOwnedAccount(selectedAccountId);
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
            BankAccount account = getOwnedAccount(selectedAccountId);
            account.withdraw(withdrawAmount);
            System.out.printf("New balance: %.2f%n", account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }
    }

    public void performTransfer() {
        String destinationId = selectAccountId(selectedAccountId);
        if (destinationId == null) {
            return;
        }
        if (!hasNumericAmount("transfer")) {
            return;
        }
        try {
            bank.transferForCustomer(loggedInCustomer.getUsername(), selectedAccountId,
                    destinationId, keyboardInput.nextDouble());
            BankAccount source = getOwnedAccount(selectedAccountId);
            System.out.printf("Transfer successful! New balance: %.2f%n", source.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    public void performCloseAccount() {
        try {
            bank.closeAccountForCustomer(loggedInCustomer.getUsername(), selectedAccountId);
            selectedAccountId = null;
            System.out.println("Account closed successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not close account: " + e.getMessage());
        }
    }

    public void performViewTransactionHistory() {
        try {
            List<String> history = getOwnedAccount(selectedAccountId).getTransactionHistory();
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

    private String openAccountOrExit() {
        System.out.println("You don't have any accounts yet.");
        System.out.println("1. Open a new account");
        System.out.println("2. Log out");
        System.out.println("3. Exit the app");
        int choice = getUserSelection(3);
        if (choice == 1) {
            return bank.createAccountForCustomer(loggedInCustomer.getUsername());
        }
        if (choice == 2) {
            performLogout();
        }
        return null;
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
                        clearSession();
                        if (result == MenuResult.EXIT) {
                            return MenuResult.EXIT;
                        }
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
        int selection = -1;
        while (selection != 10) {
            if (selectedAccountId == null) {
                if (getSelectableAccountIds().isEmpty()) {
                    selectedAccountId = openAccountOrExit();
                    if (selectedAccountId == null) {
                        // openAccountOrExit already logged out if the customer chose that.
                        return loggedInCustomer == null ? MenuResult.BACK : MenuResult.EXIT;
                    }
                } else {
                    selectedAccountId = selectAccountId(null);
                    if (selectedAccountId == null) {
                        return MenuResult.BACK;
                    }
                }
            }
            displayOptions();
            selection = getUserSelection(10);
            if (selection == 9) {
                performLogout();
                return MenuResult.BACK;
            }
            processInput(selection);
        }
        return MenuResult.EXIT;
    }
}