package test;

import main.Bank;
import main.ClientMenu;
import main.Menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ClientMenuTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @BeforeEach
    public void captureOutput() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    public void restoreOutput() {
        System.setOut(originalOut);
    }

    private ClientMenu menuWithInput(Bank bank, String input) {
        return new ClientMenu(bank, new Scanner(input));
    }

    @Test
    public void testLogoutClearsLoggedInCustomerAndSelectedAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        // Leading newline is consumed by performLogin's clearing nextLine().
        ClientMenu menu = menuWithInput(bank, "\nbhuman\npassword123\n");

        assertTrue(menu.performLogin());
        assertNotNull(menu.getLoggedInCustomer());

        menu.performLogout();

        assertNull(menu.getLoggedInCustomer());
        assertNull(menu.getSelectedAccountId());
        assertTrue(output.toString().contains("You have been logged out."));
    }

    @Test
    public void testLogoutFromBankingMenuReturnsToLoginScreen() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        bank.createAccountForCustomer("bhuman");
        // 2 = log in, pick account 1, 9 = log out, then 4 = exit from the login screen.
        ClientMenu menu = menuWithInput(bank, "2\nbhuman\npassword123\n1\n9\n4\n");

        Menu.MenuResult result = menu.run();

        assertEquals(Menu.MenuResult.EXIT, result);
        assertNull(menu.getLoggedInCustomer());
        assertNull(menu.getSelectedAccountId());
        String text = output.toString();
        int logoutIndex = text.indexOf("You have been logged out.");
        assertTrue(logoutIndex >= 0);
        // The Register / Log in menu is shown again after logging out.
        assertTrue(text.indexOf("2. Log in", logoutIndex) > logoutIndex);
    }

    @Test
    public void testLogoutWhenCustomerHasNoAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        // Log in, choose "Log out" from the no-accounts prompt, then exit.
        ClientMenu menu = menuWithInput(bank, "2\nbhuman\npassword123\n2\n4\n");

        Menu.MenuResult result = menu.run();

        assertEquals(Menu.MenuResult.EXIT, result);
        assertNull(menu.getLoggedInCustomer());
        assertTrue(output.toString().contains("You have been logged out."));
    }

    @Test
    public void testNextCustomerDoesNotInheritPreviousSelectedAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        bank.registerCustomer("josh", "password456");
        String bhumanAccount = bank.createAccountForCustomer("bhuman");
        String joshAccount = bank.createAccountForCustomer("josh");
        // Bhuman logs in, picks his account, logs out. Josh logs in and
        // should be asked to pick from only his own account.
        ClientMenu menu = menuWithInput(bank,
                "2\nbhuman\npassword123\n1\n9\n"
                + "2\njosh\npassword456\n1\n6\n10\n");

        menu.run();

        String text = output.toString();
        int joshLogin = text.lastIndexOf("Login successful!");
        String joshSession = text.substring(joshLogin);
        assertTrue(joshSession.contains("Account: " + joshAccount));
        assertTrue(!joshSession.contains(bhumanAccount));
    }

    @Test
    public void testCustomerCannotSelectAnotherCustomersAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        bank.registerCustomer("josh", "password456");
        String joshAccount = bank.createAccountForCustomer("josh");
        String bhumanAccount = bank.createAccountForCustomer("bhuman");
        // Bhuman logs in; the account list should only contain his account,
        // so option 1 selects it and option 2 is Cancel.
        ClientMenu menu = menuWithInput(bank, "2\nbhuman\npassword123\n1\n10\n");

        menu.run();

        String text = output.toString();
        assertTrue(text.contains("1. " + bhumanAccount));
        assertTrue(text.contains("2. Cancel"));
        assertTrue(!text.contains(joshAccount));
    }

    @Test
    public void testNewAccountIsAddedToLoggedInCustomer() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        // Log in, open first account from the no-accounts prompt, open another (7), exit (10).
        ClientMenu menu = menuWithInput(bank, "2\nbhuman\npassword123\n1\n7\n10\n");

        menu.run();

        assertEquals(2, bank.getAccountIdsForCustomer("bhuman").size());
        assertEquals(2, bank.getAccountIds().size());
    }
}