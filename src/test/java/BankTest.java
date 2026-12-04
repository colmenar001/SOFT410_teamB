import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests for the Bank facade. */
class BankTest {

    @Test
    void validLoginReturnsCustomer() {
        Bank bank = new Bank();
        Customer c = bank.login(952141, 191904);
        assertNotNull(c);
        assertEquals(952141, c.getCustomerNumber());
    }

    @Test
    void wrongPinReturnsNull() {
        Bank bank = new Bank();
        assertNull(bank.login(952141, 0));
    }

    @Test
    void unknownCustomerReturnsNull() {
        Bank bank = new Bank();
        assertNull(bank.login(123456, 191904));
    }

    @Test
    void addedCustomerCanLogIn() {
        Bank bank = new Bank();
        bank.addCustomer(new Customer("Test User", 111111, 2222));
        assertEquals("Test User", bank.login(111111, 2222).getName());
    }

    /** Regression test for Bug 1: customers used to share one balance. */
    @Test
    void customersHaveSeparateBalances() {
        Bank bank = new Bank();
        Customer first = bank.login(952141, 191904);
        Customer second = bank.login(989947, 717976);

        first.getChecking().deposit(100);
        first.getSavings().deposit(60);
        second.getChecking().deposit(20);
        second.getSavings().deposit(15);
        first.getChecking().withdraw(25);

        assertEquals(75.0, first.getChecking().getBalance());
        assertEquals(60.0, first.getSavings().getBalance());
        assertEquals(20.0, second.getChecking().getBalance());
        assertEquals(15.0, second.getSavings().getBalance());
        assertSame(first, bank.login(952141, 191904));
        assertEquals(75.0, bank.login(952141, 191904).getChecking().getBalance());
        assertEquals(60.0, bank.login(952141, 191904).getSavings().getBalance());
    }
}
