/**
 * A bank customer (Extract Class from the old Account class).
 *
 * Each customer owns their own checking and saving account, so balances
 * are no longer shared between everyone who logs in.
 */
public class Customer {

    private final String name;
    private final int customerNumber;
    private final int pin;

    // Composition: every customer has their own account of each type
    private final CheckingAccount checking = new CheckingAccount();
    private final SavingAccount saving = new SavingAccount();

    public Customer(String name, int customerNumber, int pin) {
        this.name = name;
        this.customerNumber = customerNumber;
        this.pin = pin;
    }

    /** Returns true if p matches this customer's PIN. */
    public boolean checkPin(int p) {
        return pin == p;
    }

    public String getName() {
        return name;
    }

    public int getCustomerNumber() {
        return customerNumber;
    }

    public CheckingAccount getChecking() {
        return checking;
    }

    public SavingAccount getSaving() {
        return saving;
    }
}
