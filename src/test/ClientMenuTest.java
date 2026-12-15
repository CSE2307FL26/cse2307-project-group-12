
package test;

import java.util.Scanner;
import main.Bank;
import main.ClientMenu;
import main.Customer;
import org.junit.jupiter.api.Test;
import static org.junit.Assert.assertEquals;

public class ClientMenuTest {
    @Test
    public void testNextCustomerSelectsTheirOwnAccountAfterLogout() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        bank.registerCustomer("bob", "password2");
        String aliceAccount = bank.createAccountForCustomer("alice");
        String bobAccount = bank.createAccountForCustomer("bob");

        String aliceSession = "2\nalice\npassword1\n1\n10\n";
        String bobSession = "2\nbob\npassword2\n1\n1\n25\n14\n";

        new ClientMenu(bank, new Scanner(aliceSession + bobSession)).run();

        assertEquals(0, bank.getAccount(bank.getCustomer("alice"), aliceAccount).getBalance(), 0.01);
        assertEquals(25, bank.getAccount(bank.getCustomer("bob"), bobAccount).getBalance(), 0.01);
    }

    @Test
    public void testOptionalNicknameWhenOpeningAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        Customer alice = bank.getCustomer("alice");

        String login = "2\nalice\npassword1\n";
        String openAccounts = "1\nChecking\n7\n\n7\nTravel Fund\n";
        String depositAndExit = "1\n25\n14\n";
        new ClientMenu(bank, new Scanner(login + openAccounts + depositAndExit)).run();

        String first = alice.getAccountIds().get(0);
        String second = alice.getAccountIds().get(1);
        String third = alice.getAccountIds().get(2);
        assertEquals(first + " (Checking)", alice.getAccountLabel(first));
        assertEquals(second, alice.getAccountLabel(second));
        assertEquals(third + " (Travel Fund)", alice.getAccountLabel(third));
        assertEquals(25, bank.getAccount(alice, first).getBalance(), 0.01);
    }

    @Test
    public void testNicknameFollowsSelectedAccountAndBlankInputCancels() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password1");
        String first = bank.createAccountForCustomer("alice");
        String second = bank.createAccountForCustomer("alice");

        String login = "2\nalice\npassword1\n1\n";
        String switchAndRename = "8\n2\n13\nTravel Fund\n";
        String cancelAndLogout = "13\n\n10\n4\n";
        new ClientMenu(bank, new Scanner(login + switchAndRename + cancelAndLogout)).run();

        assertEquals(first, bank.getCustomer("alice").getAccountLabel(first));
        assertEquals(second + " (Travel Fund)", bank.getCustomer("alice").getAccountLabel(second));
    }
}
