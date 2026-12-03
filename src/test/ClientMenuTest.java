
package test;

import java.util.Scanner;
import main.Bank;
import main.ClientMenu;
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
}
