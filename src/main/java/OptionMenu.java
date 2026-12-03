import java.text.DecimalFormat; // Import for formatting balance outputs as currency
import java.util.HashMap; // Import for storing customers by customer number
import java.util.Map;
import java.util.Scanner; // Import for capturing user input from the console

public class OptionMenu {

    Scanner menuInput = new Scanner(System.in); // Scanner object for reading user input
    DecimalFormat moneyFormat = new DecimalFormat("'$'###,##0.00"); // Currency formatter

    // Extract Class: customer identity and accounts now live in Customer
    private final Map<Integer, Customer> customers = new HashMap<>();
    private Customer currentCustomer; // the customer who is logged in

    public OptionMenu() {
        // Predefined dummy customers, each with their own accounts
        customers.put(952141, new Customer("John Smith", 952141, 191904));
        customers.put(989947, new Customer("Maria Lopez", 989947, 717976));
    }

    // Handles login process
    public void getLogin() {
        int x = 1;
        do {
            int cn = 0;
            int pn = 0;
            try {
                System.out.println("Welcome to ATM");
                System.out.println("Enter your Customer Number");
                cn = menuInput.nextInt(); // Reads customer number

                System.out.println("Enter your PIN Number");
                pn = menuInput.nextInt(); // Reads PIN
            }
            catch(Exception e) {
                // Handles non-numeric input
                System.out.println("\nInvalid Characters Only Numbers Allowed\n" + e);
                x = 2; // Prevents loop continuation on error
            }

            // Validates login credentials against that customer's own PIN
            Customer customer = customers.get(cn);
            if (customer != null && customer.checkPin(pn)) {
                currentCustomer = customer;
                System.out.println("Hello, " + currentCustomer.getName() + "!");
                getAccountType(); // Proceed to account menu
            }
            else {
                System.out.println("\nWrong Customer Number or Wrong PIN Number\n\n");
            }
        } while (x == 1); // Loop continues until valid login or exception
    }

    // Displays account type options
    public void getAccountType() {
        System.out.println("Select Account Type you want to Access");
        System.out.println("Type 1 - Checking Account");
        System.out.println("Type 2 - Savings Account");
        System.out.println("Type 3 - Exit");

        int selection = menuInput.nextInt();

        // Handles user selection
        switch (selection) {
            case 1:
                getChecking(); // Redirects to checking account menu
                break;
            case 2:
                getSaving();   // Redirects to saving account menu
                break;
            case 3:
                System.out.println("Thank you for using ATM, BYE\n"); // Exit message
                break;
            default:
                System.out.println("\n Invalid Choice \n"); // Handles invalid input
                break;
        }
    }

    // Menu for checking account options
    public void getChecking() {
        System.out.println("Checking Account");
        System.out.println("Type 1 - View Balance");
        System.out.println("Type 2 - Withdraw Money");
        System.out.println("Type 3 - Deposit Funds");
        System.out.println("Type 4 - Exit");

        int selection = menuInput.nextInt();

        // Handles user selection
        switch (selection) {
            case 1:
                // Display balance
                System.out.println("Checking Account Balance: " + moneyFormat.format(currentCustomer.getChecking().getBalance()));
                getAccountType(); // Return to main menu
                break;
            case 2:
                getWithdrawInput(currentCustomer.getChecking()); // Perform withdrawal
                getAccountType();
                break;
            case 3:
                getDepositInput(currentCustomer.getChecking()); // Perform deposit
                getAccountType();
                break;
            case 4:
                System.out.println("Thank you for using ATM, Bye"); // Exit message
                break;
            default:
                System.out.println("\nInvalid Choice\n");
                getChecking(); // Re-prompt on invalid input
                break;
        }
    }

    // Menu for saving account options
    public void getSaving() {
        System.out.println("Saving Account");
        System.out.println("Type 1 - View Balance");
        System.out.println("Type 2 - Withdraw Money");
        System.out.println("Type 3 - Deposit Funds");
        System.out.println("Type 4 - Exit");
        System.out.print("Choice: ");

        int selection = menuInput.nextInt();

        // Handles user selection
        switch (selection) {
            case 1:
                // Display balance
                System.out.println("Saving Account Balance: " + moneyFormat.format(currentCustomer.getSaving().getBalance()));
                getAccountType(); // Return to main menu
                break;
            case 2:
                getWithdrawInput(currentCustomer.getSaving()); // Perform withdrawal
                getAccountType();
                break;
            case 3:
                getDepositInput(currentCustomer.getSaving()); // Perform deposit
                getAccountType();
                break;
            case 4:
                System.out.println("Thank you for using ATM, Bye\n"); // Exit message
                break;
            default:
                System.out.println("\nInvalid Choice\n");
                getChecking(); // Re-prompt (note: this may be intended to redirect to saving, consider reviewing)
                break;
        }
    }

    // Shared withdraw prompt for any account type
    public void getWithdrawInput(BankAccount account) {
        String name = account.getName();
        System.out.println(name + " Account Balance: " + moneyFormat.format(account.getBalance()));
        System.out.print("Amount to withdraw from " + name + " Account: ");
        double amount = menuInput.nextDouble();

        switch (account.withdraw(amount)) {
            case INVALID_AMOUNT:
                System.out.println("Invalid amount. Please enter a positive number.");
                break;
            case INSUFFICIENT_FUNDS:
                System.out.println("Not enough funds.");
                break;
            case OK:
                System.out.println("New " + name + " Account Balance: " + moneyFormat.format(account.getBalance()));
                break;
        }
    }

    // Shared deposit prompt for any account type
    public void getDepositInput(BankAccount account) {
        String name = account.getName();
        System.out.println(name + " Account Balance: " + moneyFormat.format(account.getBalance()));
        System.out.print("Amount to deposit to " + name + " Account: ");
        double amount = menuInput.nextDouble();

        if (account.deposit(amount) == BankAccount.Result.INVALID_AMOUNT) {
            System.out.println("Invalid amount. Please enter a positive number.");
        } else {
            System.out.println("New " + name + " Account Balance: " + moneyFormat.format(account.getBalance()));
        }
    }
}
