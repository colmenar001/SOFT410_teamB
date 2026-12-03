/**
 * Declares ATM class, the entry point of the program.
 * ATM creates the Bank with the demo customers and hands it to an OptionMenu.
 */
public class ATM {
    // Main method: entry point of the program
    public static void main(String[] args) {
        Bank bank = new Bank(); // Creates the bank (facade over all customers)
        bank.addCustomer(new Customer("Alice Smith", 952141, 191904)); // Predefined dummy accounts
        bank.addCustomer(new Customer("Bob Jones", 989947, 717976));

        OptionMenu options = new OptionMenu(bank); // Creates an object of OptionMenu class
        options.getLogin(); // Calls the getLogin method to prompt user login
    }
}
