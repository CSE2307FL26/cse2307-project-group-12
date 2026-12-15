
package main;

import java.util.Scanner;

public class ClientMenu extends CustomerBankingMenu {
    private static final int EXIT_BANKING_MENU = 14;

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
        System.out.println("Current selected account: " + accountLabel(selectedAccountId));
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
        System.out.println("13. Set or change this account's nickname");
        System.out.println(EXIT_BANKING_MENU + ". Exit the app");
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
                new TransactionHistoryMenu(bank, keyboardInput,loggedInCustomer, selectedAccountId).run();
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
            case 13:
                performSetAccountNickname();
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
            int selection = getUserSelection(EXIT_BANKING_MENU);
            if (selection == 10) {
                return MenuResult.BACK;
            }
            if (selection == EXIT_BANKING_MENU) {
                return MenuResult.EXIT;
            }
            processInput(selection);
        }
    }
}
