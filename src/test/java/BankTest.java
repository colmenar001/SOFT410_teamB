import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests the Bank facade: login and per-customer account isolation.
 */
class BankTest {

    private static final double DELTA = 1e-9;

    private Bank bank;
    private Customer alice;
    private Customer bob;

    /** Builds a fresh bank with the two demo customers before every test. */
    @BeforeEach
    void setUp() {
        bank = new Bank();
        alice = new Customer("Alice Smith", 952141, 191904);
        bob = new Customer("Bob Jones", 989947, 717976);
        bank.addCustomer(alice);
        bank.addCustomer(bob);
    }

    @Test
    @DisplayName("Login with a valid number and PIN returns that customer")
    void loginValid() {
        assertSame(alice, bank.login(952141, 191904));
        assertSame(bob, bank.login(989947, 717976));
    }

    @Test
    @DisplayName("Login with a wrong PIN returns null")
    void loginWrongPin() {
        assertNull(bank.login(952141, 717976));
        assertNull(bank.login(952141, 0));
    }

    @Test
    @DisplayName("Login with an unknown customer number returns null")
    void loginUnknownNumber() {
        assertNull(bank.login(123456, 191904));
    }

    @Test
    @DisplayName("Bug 1 regression: customers do not share balances")
    void customersHaveSeparateAccounts() {
        Customer first = bank.login(952141, 191904);
        assertNotNull(first);
        first.getChecking().deposit(100);

        Customer second = bank.login(989947, 717976);
        assertNotNull(second);
        assertEquals(0.0, second.getChecking().getBalance(), DELTA);
        assertEquals(0.0, second.getSaving().getBalance(), DELTA);

        assertEquals(100.0, bank.login(952141, 191904).getChecking().getBalance(), DELTA);
    }
}
