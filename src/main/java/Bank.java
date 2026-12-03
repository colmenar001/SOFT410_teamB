import java.util.HashMap;
import java.util.Map;

/**
 * Facade over the bank's customers.
 *
 * The menu only asks the Bank to log a customer in; it does not need to
 * know how customers are stored or how PINs are checked.
 */
public class Bank {

    private final Map<Integer, Customer> customers = new HashMap<>(); // Customer number -> Customer

    /** Registers a customer under their customer number. */
    public void addCustomer(Customer c) {
        customers.put(c.getCustomerNumber(), c);
    }

    /**
     * Returns the customer if the number exists and the PIN is correct,
     * otherwise null.
     */
    public Customer login(int customerNumber, int pin) {
        Customer c = customers.get(customerNumber);
        if (c != null && c.checkPin(pin)) {
            return c;
        }
        return null;
    }
}
