import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests for the Customer class created by Extract Class. */
class CustomerTest {

    @Test
    void storesNameAndNumber() {
        Customer c = new Customer("John Smith", 952141, 191904);
        assertEquals("John Smith", c.getName());
        assertEquals(952141, c.getCustomerNumber());
    }

    @Test
    void correctPinIsAccepted() {
        Customer c = new Customer("John Smith", 952141, 191904);
        assertTrue(c.checkPin(191904));
    }

    @Test
    void wrongPinIsRejected() {
        Customer c = new Customer("John Smith", 952141, 191904);
        assertFalse(c.checkPin(111111));
    }

    @Test
    void hasOwnCheckingAndSavingsAccounts() {
        Customer c = new Customer("John Smith", 952141, 191904);
        assertEquals("Checking", c.getChecking().getName());
        assertEquals("Savings", c.getSavings().getName());
        assertEquals(0.0, c.getChecking().getBalance());
        assertEquals(0.0, c.getSavings().getBalance());
    }
}
