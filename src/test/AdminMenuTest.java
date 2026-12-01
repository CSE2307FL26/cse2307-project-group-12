package test;

import main.AdminMenu;
import main.Bank;

import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AdminMenuTest {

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

    @Test
    public void testViewAllCustomersShowsEachCustomerAndTheirAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");
        bank.registerCustomer("harry", "password456");
        String owenFirst = bank.createAccountForCustomer("owen");
        String owenSecond = bank.createAccountForCustomer("owen");
        String harryAccount = bank.createAccountForCustomer("harry");
        bank.getAccount(owenFirst).deposit(100);
        AdminMenu menu = new AdminMenu(bank, new Scanner(""));

        menu.performViewAllCustomers();

        String text = output.toString();
        assertTrue(text.contains("1. owen"));
        assertTrue(text.contains("2. harry"));
        assertTrue(text.contains(owenFirst + ": 100.00"));
        assertTrue(text.contains(owenSecond + ": 0.00"));
        assertTrue(text.contains(harryAccount + ": 0.00"));
        // Owen's accounts are listed under Owen, before Harry.
        assertTrue(text.indexOf(owenSecond) < text.indexOf("2. harry"));
        assertTrue(text.indexOf(harryAccount) > text.indexOf("2. harry"));
    }

    @Test
    public void testViewAllCustomersShowsCustomerWithNoAccounts() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");
        AdminMenu menu = new AdminMenu(bank, new Scanner(""));

        menu.performViewAllCustomers();

        String text = output.toString();
        assertTrue(text.contains("1. owen"));
        assertTrue(text.contains("(no accounts)"));
    }

    @Test
    public void testViewAllCustomersWhenNoneRegistered() {
        Bank bank = new Bank();
        AdminMenu menu = new AdminMenu(bank, new Scanner(""));

        menu.performViewAllCustomers();

        assertTrue(output.toString().contains("There are no registered customers."));
    }

    @Test
    public void testViewAllCustomersFromAdminMenu() {
        Bank bank = new Bank();
        bank.registerCustomer("owen", "password123");
        // 3 = view all customers, 4 = exit.
        AdminMenu menu = new AdminMenu(bank, new Scanner("3\n4\n"));

        menu.run();

        assertTrue(output.toString().contains("Registered customers:"));
        assertTrue(output.toString().contains("1. owen"));
    }
}