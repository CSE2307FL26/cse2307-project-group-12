
package test;

import main.Customer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

public class CustomerTest {

    @Test
    public void testGetUsername() {
        Customer customer = new Customer("owen", "password123");

        assertEquals("owen", customer.getUsername());
    }

    @Test
    public void testCorrectPassword() {
        Customer customer = new Customer("owen", "password123");

        assertTrue(customer.checkPassword("password123"));
    }

    @Test
    public void testIncorrectPassword() {
        Customer customer = new Customer("owen", "password123");

        assertFalse(customer.checkPassword("wrongPassword"));
    }

    @Test
    public void testNullPasswordDoesNotMatch() {
        Customer customer = new Customer("owen", "password123");

        assertFalse(customer.checkPassword(null));
    }

    @Test
    public void testCustomerWithZeroAccounts() {
        Customer customer = new Customer("owen", "password123");

        assertEquals(0, customer.getAccountIds().size());
    }

    @Test
    public void testCustomerWithTwoAccounts() {
        Customer customer = new Customer("owen", "password123");

        customer.addAccount("account1");
        customer.addAccount("account2");

        assertEquals(2, customer.getAccountIds().size());
    }

    @Test
    public void testAccountCountAfterRemovingAccount() {
        Customer customer = new Customer("owen", "password123");

        customer.addAccount("account1");
        customer.addAccount("account2");
        customer.removeAccount("account1");

        assertEquals(1, customer.getAccountIds().size());
    }

    @Test
    public void testRenamingAccountKeepsIdsAndOrder() {
        Customer customer = new Customer("alice", "password");
        customer.addAccount("account1");
        customer.addAccount("account2");

        customer.setAccountNickname("account1", "Savings");
        customer.setAccountNickname("account1", "  Rainy Day  ");

        assertEquals("account1 (Rainy Day)", customer.getAccountLabel("account1"));
        assertEquals("account2", customer.getAccountLabel("account2"));
        assertEquals("account1", customer.getAccountIds().get(0));
        assertEquals("account2", customer.getAccountIds().get(1));
    }

    @Test
    public void testCannotNicknameAnotherCustomersAccount() {
        Customer alice = new Customer("alice", "password1");
        Customer bob = new Customer("bob", "password2");
        alice.addAccount("account1");
        alice.setAccountNickname("account1", "Rent");

        try {
            bob.setAccountNickname("account1", "Bills");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertEquals("account1", bob.getAccountLabel("account1"));
        assertEquals("account1 (Rent)", alice.getAccountLabel("account1"));
        assertTrue(bob.getAccountIds().isEmpty());
    }

    @Test
    public void testInvalidNicknameKeepsPreviousName() {
        Customer customer = new Customer("alice", "password");
        customer.addAccount("account1");
        customer.setAccountNickname("account1", "Savings");

        try {
            customer.setAccountNickname("account1", "  ");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertEquals("account1 (Savings)", customer.getAccountLabel("account1"));
    }

    @Test
    public void testRemovingAccountRemovesNickname() {
        Customer customer = new Customer("alice", "password");
        customer.addAccount("account1");
        customer.setAccountNickname("account1", "Savings");
        customer.removeAccount("account1");

        assertEquals("account1", customer.getAccountLabel("account1"));
    }

    @Test
    public void testChangePassword() {
        Customer customer = new Customer("owen", "oldPassword");

        customer.changePassword("oldPassword", "newPassword");

        assertTrue(customer.checkPassword("newPassword"));
        assertFalse(customer.checkPassword("oldPassword"));
    }

    @Test
    public void testChangePasswordWrongCurrentPassword() {
        Customer customer = new Customer("owen", "oldPassword");

        try {
            customer.changePassword("wrongPassword", "newPassword");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertTrue(customer.checkPassword("oldPassword"));
    }

    @Test
    public void testChangePasswordEmptyNewPassword() {
        Customer customer = new Customer("owen", "oldPassword");

        try {
            customer.changePassword("oldPassword", "");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertTrue(customer.checkPassword("oldPassword"));
    }

    @Test
    public void testChangePasswordSamePassword() {
        Customer customer = new Customer("owen", "oldPassword");

        try {
            customer.changePassword("oldPassword", "oldPassword");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        assertTrue(customer.checkPassword("oldPassword"));
    }
}
