import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Preserves credential checks after Account was replaced by Customer. */
class CustomerIdentityTest {
    @Test
    void customerRetainsIdentityAfterAccountTransactions() {
        Customer customer = new Customer("John Smith", 952141, 191904);
        customer.getChecking().deposit(10);
        assertEquals("John Smith", customer.getName());
        assertEquals(952141, customer.getCustomerNumber());
        assertTrue(customer.checkPin(191904));
        assertFalse(customer.checkPin(717976));
    }

    @Test
    void customerCredentialsAreIndependent() {
        Customer first = new Customer("John Smith", 952141, 191904);
        Customer second = new Customer("Maria Lopez", 989947, 717976);
        assertEquals(952141, first.getCustomerNumber());
        assertEquals(989947, second.getCustomerNumber());
        assertTrue(first.checkPin(191904));
        assertTrue(second.checkPin(717976));
        assertFalse(first.checkPin(717976));
        assertFalse(second.checkPin(191904));
    }
}
