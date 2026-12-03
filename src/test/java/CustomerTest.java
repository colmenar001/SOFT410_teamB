import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests the Customer class: PIN check and starting balances.
 */
class CustomerTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("checkPin accepts the correct PIN")
    void checkPinCorrect() {
        Customer c = new Customer("Alice Smith", 952141, 191904);
        assertTrue(c.checkPin(191904));
    }

    @Test
    @DisplayName("checkPin rejects a wrong PIN")
    void checkPinWrong() {
        Customer c = new Customer("Alice Smith", 952141, 191904);
        assertFalse(c.checkPin(717976));
        assertFalse(c.checkPin(0));
    }

    @Test
    @DisplayName("New customer starts with zero checking and saving balances")
    void newCustomerHasZeroBalances() {
        Customer c = new Customer("Bob Jones", 989947, 717976);
        assertEquals(0.0, c.getChecking().getBalance(), DELTA);
        assertEquals(0.0, c.getSaving().getBalance(), DELTA);
    }

    @Test
    @DisplayName("Getters return the values given to the constructor")
    void getters() {
        Customer c = new Customer("Bob Jones", 989947, 717976);
        assertEquals("Bob Jones", c.getName());
        assertEquals(989947, c.getCustomerNumber());
    }
}
