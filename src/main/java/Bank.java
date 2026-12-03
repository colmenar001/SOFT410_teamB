import java.util.HashMap;
import java.util.Map;

/**
 * Facade for the banking side of the ATM.
 *
 * The menu talks only to Bank. Bank hides how customers and their
 * accounts are stored and how a login is checked. This replaces the old
 * inheritance (OptionMenu extends Account) with composition.
 */
public class Bank {

    private final Map<Integer, Customer> customers = new HashMap<>();

    /** Creates a bank loaded with the two test customers. */
    public Bank() {
        addCustomer(new Customer("John Smith", 952141, 191904));
        addCustomer(new Customer("Maria Lopez", 989947, 717976));
    }

    public void addCustomer(Customer customer) {
        customers.put(customer.getCustomerNumber(), customer);
    }

    /**
     * Returns the customer if the number and PIN match, otherwise null.
     */
    public Customer login(int customerNumber, int pin) {
        Customer customer = customers.get(customerNumber);
        if (customer != null && customer.checkPin(pin)) {
            return customer;
        }
        return null;
    }
}
