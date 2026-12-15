package main;

import java.util.List;
import java.util.Scanner;

public class TransactionHistoryMenu extends Menu {
    private final Customer customer;
    private final String accountId;

    public TransactionHistoryMenu(Bank bank, Scanner keyboardInput,Customer customer, String accountId) {
        super(bank, keyboardInput);
        this.customer = customer;
        this.accountId = accountId;
    }

    @Override
    public MenuResult run() {
        while (true) {
            System.out.println("Transaction history for " + accountId + ":");
            System.out.println("1. View all transactions");
            System.out.println("2. View most recent transaction");
            System.out.println("3. View number of transactions");
            System.out.println("4. Back");
            int selection = getUserSelection(4);
            if (selection == 4) {
                return MenuResult.BACK;
            }

            try {
                List<String> history = bank.getAccount(customer, accountId).getTransactionHistory();
                processInput(selection, history);
            } catch (IllegalArgumentException e) {
                System.out.println("Could not load transaction history: " + e.getMessage());
                return MenuResult.BACK;
            }
        }
    }
    private void processInput(int selection, List<String> history) {
        switch (selection) {
            case 1:
                if (history.isEmpty()) {
                    System.out.println("No transactions yet for " + accountId + ".");
                } else {
                    for (int i = 0; i < history.size(); i++) {
                        System.out.println((i + 1) + ". " + history.get(i));
                    }
                }
                break;
            case 2:
                if (history.isEmpty()) {
                    System.out.println("No transactions yet for " + accountId + ".");
                } else {
                    System.out.println("Most recent transaction: " + history.getLast());
                }
                break;
            case 3:
                System.out.println("Total number of transactions for " + accountId + ": " + history.size());
                break;
        }
    }

}
