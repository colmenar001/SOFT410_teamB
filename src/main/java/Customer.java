/**
 * A bank customer (Extract Class).
 *
 * Holds the customer's identity (name, customer number, PIN) and the
 * customer's own checking and savingss accounts. This data used to live in
 * Account, which OptionMenu inherited, so every customer shared one set
 * of balances.
 */
public class Customer {

    private final String name;
    private final int customerNumber;
    private final int pin;
    private final BankAccount checking = new CheckingAccount();
    private final BankAccount savings = new SavingsAccount();

    public Customer(String name, int customerNumber, int pin) {
        this.name = name;
        this.customerNumber = customerNumber;
        this.pin = pin;
    }

    /** Moved here from the menu (Move Method): checks a PIN against this customer's PIN. */
    public boolean checkPin(int enteredPin) {
        return pin == enteredPin;
    }

    public String getName() {
        return name;
    }

    public int getCustomerNumber() {
        return customerNumber;
    }

    public BankAccount getChecking() {
        return checking;
    }

    public BankAccount getSavings() {
        return savings;
    }
}
