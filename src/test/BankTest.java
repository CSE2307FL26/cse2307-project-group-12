package test;

import java.util.List;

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
        bank.registerCustomer("alice", "password123");
        String accountId = bank.createAccountForCustomer("alice");

        bank.closeAccount(bank.getCustomer("alice"), accountId);

        try {
            bank.getAccount(accountId);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testCloseNonexistentAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");

        try {
            bank.closeAccount(bank.getCustomer("alice"), "12345");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    public void testCloseAccountWithBalance() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        Customer alice = bank.getCustomer("alice");
        String accountId = bank.createAccountForCustomer("alice");
        bank.getAccount(accountId).deposit(100);

        try {
            bank.closeAccount(alice, accountId);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertEquals(100, bank.getAccount(alice, accountId).getBalance(), 0.01);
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
        bank.registerCustomer("alice", "password123");
        String firstId = bank.createAccountForCustomer("alice");
        bank.closeAccount(bank.getCustomer("alice"), firstId);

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
        bank.registerCustomer("alice", "password123");
        bank.registerCustomer("bob", "password456");

        String firstAccount = bank.createAccountForCustomer("alice");
        String secondAccount = bank.createAccountForCustomer("alice");
        String bobAccount = bank.createAccountForCustomer("bob");

        bank.closeAccount(bank.getCustomer("alice"), firstAccount);

        assertTrue(!bank.getAccountIds().contains(firstAccount));
        assertTrue(!bank.getCustomer("alice").getAccountIds().contains(firstAccount));

        assertTrue(bank.getAccountIds().contains(secondAccount));
        assertTrue(bank.getCustomer("alice").getAccountIds().contains(secondAccount));

        assertTrue(bank.getAccountIds().contains(bobAccount));
        assertTrue(bank.getCustomer("bob").getAccountIds().contains(bobAccount));
    }

    @Test
    public void testCustomerCanGetOwnAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        Customer alice = bank.getCustomer("alice");
        String accountId = bank.createAccountForCustomer("alice");

        assertSame(bank.getAccount(accountId), bank.getAccount(alice, accountId));
    }

    @Test
    public void testCustomerCannotGetAnotherCustomersAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        bank.registerCustomer("bob", "password456");
        Customer alice = bank.getCustomer("alice");
        bank.createAccountForCustomer("alice");
        String bobAccountId = bank.createAccountForCustomer("bob");

        try {
            bank.getAccount(alice, bobAccountId);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }
    }

    @Test
    public void testCustomerCanCloseOwnAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        Customer alice = bank.getCustomer("alice");
        String accountId = bank.createAccountForCustomer("alice");

        bank.closeAccount(alice, accountId);

        assertTrue(!bank.getAccountIds().contains(accountId));
        assertTrue(!alice.getAccountIds().contains(accountId));
    }

    @Test
    public void testCustomerCannotCloseAnotherCustomersAccount() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        bank.registerCustomer("bob", "password456");
        Customer alice = bank.getCustomer("alice");
        bank.createAccountForCustomer("alice");
        String bobAccountId = bank.createAccountForCustomer("bob");

        try {
            bank.closeAccount(alice, bobAccountId);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }

        assertTrue(bank.getAccountIds().contains(bobAccountId));
        assertTrue(bank.getCustomer("bob").getAccountIds().contains(bobAccountId));
    }

    @Test
    public void testTransferBetweenOwnAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        Customer alice = bank.getCustomer("alice");
        String source = bank.createAccountForCustomer("alice");
        String destination = bank.createAccountForCustomer("alice");
        bank.getAccount(alice, source).deposit(100);

        bank.transferForCustomer(alice, source, alice, destination, 25);

        assertEquals(75, bank.getAccount(alice, source).getBalance(), 0.01);
        assertEquals(25, bank.getAccount(alice, destination).getBalance(), 0.01);
    }

    @Test
    public void testTransferToAnotherCustomer() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        bank.registerCustomer("bob", "password456");
        Customer alice = bank.getCustomer("alice");
        Customer bob = bank.getCustomer("bob");
        String source = bank.createAccountForCustomer("alice");
        String destination = bank.createAccountForCustomer("bob");
        bank.getAccount(alice, source).deposit(100);

        bank.transferForCustomer(alice, source, bob, destination, 40);

        assertEquals(60, bank.getAccount(alice, source).getBalance(), 0.01);
        assertEquals(40, bank.getAccount(bob, destination).getBalance(), 0.01);
    }

    @Test
    public void testTransferRejectsAnotherCustomersSource() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        bank.registerCustomer("bob", "password456");
        Customer alice = bank.getCustomer("alice");
        String source = bank.createAccountForCustomer("bob");
        String destination = bank.createAccountForCustomer("alice");
        BankAccount from = bank.getAccount(source);
        BankAccount to = bank.getAccount(destination);
        from.deposit(100);
        List<String> history = from.getTransactionHistory();

        try {
            bank.transferForCustomer(alice, source, alice, destination, 40);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }

        assertEquals(100, from.getBalance(), 0.01);
        assertEquals(0, to.getBalance(), 0.01);
        assertEquals(history, from.getTransactionHistory());
        assertTrue(to.getTransactionHistory().isEmpty());
    }

    @Test
    public void testTransferRejectsAccountOutsideSelectedRecipient() {
        Bank bank = new Bank();
        bank.registerCustomer("alice", "password123");
        bank.registerCustomer("bob", "password456");
        Customer alice = bank.getCustomer("alice");
        Customer bob = bank.getCustomer("bob");
        String source = bank.createAccountForCustomer("alice");
        String destination = bank.createAccountForCustomer("alice");
        BankAccount from = bank.getAccount(source);
        BankAccount to = bank.getAccount(destination);
        from.deposit(100);
        List<String> history = from.getTransactionHistory();

        try {
            bank.transferForCustomer(alice, source, bob, destination, 40);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception.
        }

        assertEquals(100, from.getBalance(), 0.01);
        assertEquals(0, to.getBalance(), 0.01);
        assertEquals(history, from.getTransactionHistory());
        assertTrue(to.getTransactionHistory().isEmpty());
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
    public void testGetCustomersReturnsAllRegisteredCustomers() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");
        bank.registerCustomer("harry", "password456");

        assertEquals(2, bank.getCustomers().size());
        assertEquals("owen", bank.getCustomers().get(0).getUsername());
        assertEquals("harry", bank.getCustomers().get(1).getUsername());
    }

    @Test
    public void testGetCustomersIsEmptyWhenNoOneRegistered() {
        Bank bank = new Bank();

        assertEquals(0, bank.getCustomers().size());
    }

    @Test
    public void testGetCustomersIncludesTheirAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");
        String accountId = bank.createAccountForCustomer("owen");

        Customer owen = bank.getCustomers().get(0);

        assertTrue(owen.getAccountIds().contains(accountId));
    }

    @Test
    public void testGetCustomersCannotChangeBankCustomers() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");

        bank.getCustomers().clear();

        assertEquals(1, bank.getCustomers().size());
    }
}