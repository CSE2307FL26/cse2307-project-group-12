package test;

import main.BankAccount;
import main.Bank;
import main.Customer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.jupiter.api.Test;

public class BankTest {

    @Test
    public void testGetAccountReturnsCorrectAccount() {
        Bank bank = new Bank();
        BankAccount expectedAccount = new BankAccount();
        bank.addAccount("12345", expectedAccount);

        BankAccount actualAccount = bank.getAccount("12345");

        assertSame(expectedAccount, actualAccount);
    }

    @Test
    public void testGetAccountRejectsInvalidId() {
        Bank bank = new Bank();

        try {
            bank.getAccount("12345");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }
    
    @Test
    public void testAddAccountRejectsDuplicateId() {
        Bank bank = new Bank();
        bank.addAccount("12345", new BankAccount());

        try {
            bank.addAccount("12345", new BankAccount());
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }

    }

    @Test
    public void testAddAccountRejectsEmptyId() {
        Bank bank = new Bank();

        try {
            bank.addAccount("", new BankAccount());
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testAddAccountRejectsNullId() {
        Bank bank = new Bank();

        try {
            bank.addAccount(null, new BankAccount());
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testAddAccountRejectsNullAccount() {
        Bank bank = new Bank();

        try {
            bank.addAccount("12345", null);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testDuplicateIdKeepsOriginalAccount() {
        Bank bank = new Bank();
        BankAccount originalAccount = new BankAccount();
        bank.addAccount("12345", originalAccount);

        try {
            bank.addAccount("12345", new BankAccount());
        } catch (IllegalArgumentException e) {
            // Goal of test is check that the original account is still present, so we can ignore the exception.
        }

        assertSame(originalAccount, bank.getAccount("12345"));
    }

    @Test
    public void testCloseAccount() {
        Bank bank = new Bank();
        bank.addAccount("12345", new BankAccount());

        bank.closeAccount("12345");

        try {
            bank.getAccount("12345");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testCloseNonexistentAccount() {
        Bank bank = new Bank();

        try {
            bank.closeAccount("12345");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testCloseAccountWithBalance() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        account.deposit(100);
        bank.addAccount("12345", account);

        try {
            bank.closeAccount("12345");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertEquals(100, bank.getAccount("12345").getBalance(), 0.01);
    }
        
    @Test
    public void testCreateAccountAddsAccountToBank() {
        Bank bank = new Bank();

        String accountId = bank.createAccount();

        assertTrue(bank.getAccountIds().contains(accountId));
        assertEquals(0, bank.getAccount(accountId).getBalance(), 0.01);
    }

    @Test
    public void testCreateAccountGivesUniqueIds() {
        Bank bank = new Bank();

        String firstId = bank.createAccount();
        String secondId = bank.createAccount();

        assertNotEquals(firstId, secondId);
        assertEquals(2, bank.getAccountIds().size());
    }

    @Test
    public void testCreateAccountSkipsExistingId() {
        Bank bank = new Bank();
        BankAccount existingAccount = new BankAccount();
        bank.addAccount("account1", existingAccount);

        String newId = bank.createAccount();

        assertNotEquals("account1", newId);
        assertSame(existingAccount, bank.getAccount("account1"));
    }

    @Test
    public void testCreateAccountDoesNotReuseClosedId() {
        Bank bank = new Bank();
        String firstId = bank.createAccount();
        bank.closeAccount(firstId);

        String secondId = bank.createAccount();

        assertNotEquals(firstId, secondId);
    }

    @Test
    public void testTransferHistoryIdentifiesTheOtherAccount() {
        Bank bank = new Bank();
        String sourceId = bank.createAccount();
        String destinationId = bank.createAccount();
        BankAccount source = bank.getAccount(sourceId);
        BankAccount destination = bank.getAccount(destinationId);
        source.deposit(100);

        source.transfer(destination, 40);

        assertEquals("Transfer to " + destinationId + ": 40.00 | Balance: 60.00", source.getTransactionHistory().get(1));
        assertEquals("Transfer from " + sourceId + ": 40.00 | Balance: 40.00", destination.getTransactionHistory().get(0));
    }

    @Test
    public void testRegisterCustomer() {
        Bank bank = new Bank();

        bank.registerCustomer("owen", "password123");

        assertEquals("owen", bank.getCustomer("owen").getUsername());
    }

    @Test
    public void testDuplicateUsernameNotAllowed() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");

        try {
            bank.registerCustomer("owen", "password456");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testEmptyUsernameNotAllowed() {
        Bank bank = new Bank();

        try {
            bank.registerCustomer("", "password123");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testUsernameWithSpacesNotAllowed() {
        Bank bank = new Bank();

        try {
            bank.registerCustomer("owen block", "password123");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testEmptyPasswordNotAllowed() {
        Bank bank = new Bank();

        try {
            bank.registerCustomer("owen", "");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testGetNonexistentCustomer() {
        Bank bank = new Bank();

        try {
            bank.getCustomer("unknown");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testNullUsernameNotAllowed() {
        Bank bank = new Bank();

        try {
            bank.registerCustomer(null, "password123");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testNullPasswordNotAllowed() {
        Bank bank = new Bank();

        try {
            bank.registerCustomer("owen", null);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testLoginReturnsCorrectCustomer() {
        Bank bank = new Bank();
        bank.registerCustomer("customer1", "password123");
        bank.registerCustomer("customer2", "password456");
        Customer expectedCustomer = bank.getCustomer("customer2");

        Customer actualCustomer = bank.loginCustomer("customer2", "password456");

        assertSame(expectedCustomer, actualCustomer);
    }

    @Test
    public void testLoginRejectsIncorrectPassword() {
        Bank bank = new Bank();
        bank.registerCustomer("customer1", "password123");

        try {
            bank.loginCustomer("customer1", "wrongPassword");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testLoginRejectsUnknownUsername() {
        Bank bank = new Bank();
        bank.registerCustomer("customer1", "password123");

        try {
            bank.loginCustomer("unknown", "password123");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testLoginRejectsEmptyUsername() {
        Bank bank = new Bank();
        bank.registerCustomer("customer1", "password123");

        try {
            bank.loginCustomer("", "password123");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testLoginRejectsEmptyPassword() {
        Bank bank = new Bank();
        bank.registerCustomer("customer1", "password123");

        try {
            bank.loginCustomer("customer1", "");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testLoginRejectsNullUsername() {
        Bank bank = new Bank();
        bank.registerCustomer("customer1", "password123");

        try {
            bank.loginCustomer(null, "password123");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testLoginRejectsNullPassword() {
        Bank bank = new Bank();
        bank.registerCustomer("customer1", "password123");

        try {
            bank.loginCustomer("customer1", null);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testLoginAcceptsPasswordWithSpaces() {
        Bank bank = new Bank();
        bank.registerCustomer("customer1", "my password 123");
        Customer expectedCustomer = bank.getCustomer("customer1");

        Customer actualCustomer = bank.loginCustomer("customer1", "my password 123");

        assertSame(expectedCustomer, actualCustomer);
    }

    @Test
    public void testCustomerCanOwnMultipleAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");

        String firstId = bank.createAccountForCustomer("owen");
        String secondId = bank.createAccountForCustomer("owen");

        assertNotEquals(firstId, secondId);
        assertEquals(2, bank.getCustomer("owen").getAccountIds().size());
        assertTrue(bank.getCustomer("owen").getAccountIds().contains(firstId));
        assertTrue(bank.getCustomer("owen").getAccountIds().contains(secondId));
    }

    @Test
    public void testDifferentCustomersHaveDifferentAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");
        bank.registerCustomer("harry", "password456");

        String owenAccount = bank.createAccountForCustomer("owen");
        String harryAccount = bank.createAccountForCustomer("harry");

        assertTrue(bank.getCustomer("owen").getAccountIds().contains(owenAccount));
        assertTrue(bank.getCustomer("harry").getAccountIds().contains(harryAccount));
        assertTrue(!bank.getCustomer("owen").getAccountIds().contains(harryAccount));
    }

    @Test
    public void testCannotCreateAccountForUnknownCustomer() {
        Bank bank = new Bank();

        try {
            bank.createAccountForCustomer("unknown");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertEquals(0, bank.getAccountIds().size());
    }

    @Test
    public void testClosingAccountRemovesItFromCustomer() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");

        String accountId = bank.createAccountForCustomer("owen");

        bank.closeAccount(accountId);

        assertTrue(!bank.getCustomer("owen").getAccountIds().contains(accountId));
        assertTrue(!bank.getAccountIds().contains(accountId));
    }

    @Test
    public void testCustomerOnlySeesTheirOwnAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        bank.registerCustomer("josh", "password456");

        String bhumanAccount = bank.createAccountForCustomer("bhuman");
        String joshAccount = bank.createAccountForCustomer("josh");

        assertEquals(1, bank.getAccountIdsForCustomer("bhuman").size());
        assertTrue(bank.getAccountIdsForCustomer("bhuman").contains(bhumanAccount));
        assertTrue(!bank.getAccountIdsForCustomer("bhuman").contains(joshAccount));
    }

    @Test
    public void testCustomerCanGetTheirOwnAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        String accountId = bank.createAccountForCustomer("bhuman");

        assertSame(bank.getAccount(accountId), bank.getAccountForCustomer("bhuman", accountId));
    }

    @Test
    public void testCustomerCannotGetAnotherCustomersAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        bank.registerCustomer("josh", "password456");
        String joshAccount = bank.createAccountForCustomer("josh");

        try {
            bank.getAccountForCustomer("bhuman", joshAccount);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testCustomerCannotGetUnownedAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        String unownedAccount = bank.createAccount();

        try {
            bank.getAccountForCustomer("bhuman", unownedAccount);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testCustomerCanTransferBetweenTheirOwnAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        String first = bank.createAccountForCustomer("bhuman");
        String second = bank.createAccountForCustomer("bhuman");
        bank.getAccount(first).deposit(100);

        bank.transferForCustomer("bhuman", first, second, 40);

        assertEquals(60, bank.getAccount(first).getBalance(), 0.001);
        assertEquals(40, bank.getAccount(second).getBalance(), 0.001);
    }

    @Test
    public void testCustomerCannotTransferFromAnotherCustomersAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        bank.registerCustomer("josh", "password456");
        String bhumanAccount = bank.createAccountForCustomer("bhuman");
        String joshAccount = bank.createAccountForCustomer("josh");
        bank.getAccount(joshAccount).deposit(100);

        try {
            bank.transferForCustomer("bhuman", joshAccount, bhumanAccount, 50);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertEquals(100, bank.getAccount(joshAccount).getBalance(), 0.001);
        assertEquals(0, bank.getAccount(bhumanAccount).getBalance(), 0.001);
    }

    @Test
    public void testCustomerCannotTransferIntoAnotherCustomersAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        bank.registerCustomer("josh", "password456");
        String bhumanAccount = bank.createAccountForCustomer("bhuman");
        String joshAccount = bank.createAccountForCustomer("josh");
        bank.getAccount(bhumanAccount).deposit(100);

        try {
            bank.transferForCustomer("bhuman", bhumanAccount, joshAccount, 50);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertEquals(100, bank.getAccount(bhumanAccount).getBalance(), 0.001);
        assertEquals(0, bank.getAccount(joshAccount).getBalance(), 0.001);
    }

    @Test
    public void testCustomerCanCloseTheirOwnAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        String accountId = bank.createAccountForCustomer("bhuman");

        bank.closeAccountForCustomer("bhuman", accountId);

        assertTrue(!bank.getAccountIds().contains(accountId));
        assertTrue(!bank.getAccountIdsForCustomer("bhuman").contains(accountId));
    }

    @Test
    public void testCustomerCannotCloseAnotherCustomersAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("bhuman", "password123");
        bank.registerCustomer("josh", "password456");
        String joshAccount = bank.createAccountForCustomer("josh");

        try {
            bank.closeAccountForCustomer("bhuman", joshAccount);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertTrue(bank.getAccountIds().contains(joshAccount));
        assertTrue(bank.getAccountIdsForCustomer("josh").contains(joshAccount));
    }
}