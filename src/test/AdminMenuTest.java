package test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Scanner;
import main.AdminMenu;
import main.Bank;
import main.BankAccount;
import main.ClientMenu;
import main.Customer;
import main.Menu;
import org.junit.jupiter.api.Test;

public class AdminMenuTest {

    // Admin menu options: 4 = freeze, 5 = unfreeze, 6 = back, 7 = exit
    private static final String FREEZE = "4\n";
    private static final String UNFREEZE = "5\n";
    private static final String BACK = "6\n";
    private static final String EXIT = "7\n";

    @Test
    public void testAdminCanReturnToMainMenu() {
        AdminMenu menu = new AdminMenu(new Bank(), new Scanner(BACK));
        assertEquals(Menu.MenuResult.BACK, menu.run());
    }

    @Test
    public void testAdminCanExitApp() {
        AdminMenu menu = new AdminMenu(new Bank(), new Scanner(EXIT));
        assertEquals(Menu.MenuResult.EXIT, menu.run());
    }

    @Test
    public void testAdminCanFreezeCustomerAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        String accountId = bank.createAccountForCustomer("alice");

        // Freeze -> customer 1 (alice) -> account 1 -> exit
        new AdminMenu(bank, new Scanner(FREEZE + "1\n1\n" + EXIT)).run();

        Customer alice = bank.getCustomer("alice");
        assertTrue(bank.getAccount(alice, accountId).isFrozen());
    }

    @Test
    public void testAdminCanUnfreezeCustomerAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        String accountId = bank.createAccountForCustomer("alice");
        Customer alice = bank.getCustomer("alice");
        bank.getAccount(alice, accountId).freeze();

        new AdminMenu(bank, new Scanner(UNFREEZE + "1\n1\n" + EXIT)).run();

        assertFalse(bank.getAccount(alice, accountId).isFrozen());
    }

    @Test
    public void testAdminFreezesOnlyTheSelectedAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        bank.registerCustomer("bob", "password2");
        String aliceAccount = bank.createAccountForCustomer("alice");
        String bobFirst = bank.createAccountForCustomer("bob");
        String bobSecond = bank.createAccountForCustomer("bob");

        // Freeze -> customer 2 (bob) -> account 2 -> exit
        new AdminMenu(bank, new Scanner(FREEZE + "2\n2\n" + EXIT)).run();

        assertFalse(bank.getAccount(bank.getCustomer("alice"), aliceAccount).isFrozen());
        assertFalse(bank.getAccount(bank.getCustomer("bob"), bobFirst).isFrozen());
        assertTrue(bank.getAccount(bank.getCustomer("bob"), bobSecond).isFrozen());
    }

    @Test
    public void testCancellingFreezeLeavesAccountUnfrozen() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        String accountId = bank.createAccountForCustomer("alice");

        // Freeze -> customer list shows "2. Cancel" -> exit
        new AdminMenu(bank, new Scanner(FREEZE + "2\n" + EXIT)).run();

        assertFalse(bank.getAccount(bank.getCustomer("alice"), accountId).isFrozen());
    }

    @Test
    public void testCustomerCannotDepositIntoFrozenAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        String accountId = bank.createAccountForCustomer("alice");
        BankAccount account = bank.getAccount(bank.getCustomer("alice"), accountId);
        account.freeze();

        // Log in -> select account 1 -> deposit 25 -> log out -> exit the app
        new ClientMenu(bank, new Scanner("2\nalice\npassword1\n1\n1\n25\n10\n4\n")).run();

        assertEquals(0, account.getBalance(), 0.01);
    }

    @Test
    public void testCustomerCanDepositAfterAdminUnfreezes() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        String accountId = bank.createAccountForCustomer("alice");
        BankAccount account = bank.getAccount(bank.getCustomer("alice"), accountId);

        new AdminMenu(bank, new Scanner(FREEZE + "1\n1\n" + UNFREEZE + "1\n1\n" + EXIT)).run();
        new ClientMenu(bank, new Scanner("2\nalice\npassword1\n1\n1\n25\n10\n4\n")).run();

        assertEquals(25, account.getBalance(), 0.01);
    }
}