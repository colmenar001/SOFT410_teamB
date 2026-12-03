import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AccountTest {
    @Test
    void credentialsStartAtZero() {
        Account account = new Account();
        assertEquals(0, account.getCustomerNumber());
        assertEquals(0, account.getPinNumber());
    }

    @Test
    void credentialsCanBeUpdatedIndependently() {
        Account account = new Account();
        account.setCustomerNumber(952141);
        account.setPinNumber(191904);
        assertEquals(952141, account.getCustomerNumber());
        assertEquals(191904, account.getPinNumber());
        account.setCustomerNumber(989947);
        assertEquals(989947, account.getCustomerNumber());
        assertEquals(191904, account.getPinNumber());
        account.setPinNumber(717976);
        assertEquals(989947, account.getCustomerNumber());
        assertEquals(717976, account.getPinNumber());
        assertEquals(0, new Account().getCustomerNumber());
    }
}
