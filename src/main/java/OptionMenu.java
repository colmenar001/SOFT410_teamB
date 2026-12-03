import java.text.DecimalFormat; // Import for formatting balance outputs as currency
import java.util.HashMap; // Import for the option-number -> MenuAction lookup
import java.util.Map;
import java.util.Scanner; // Import for capturing user input from the console

/**
 * The ATM's console user interface: login, account type menu and account menu.
 * All banking data and rules live behind the Bank facade.
 */
public class OptionMenu {

    // Move Field: shared text and formatting kept in one place (was repeated in several methods/classes)
    private static final DecimalFormat MONEY = new DecimalFormat("'$'###,##0.00");
    private static final String GOODBYE = "Thank you for using ATM, BYE\n";
    private static final String INVALID_CHOICE = "\nInvalid Choice\n";

    private final Bank bank;      // Facade: the menu has a Bank instead of being an Account
    private final Scanner input;  // One injected Scanner, so tests can script the input
    private Customer currentCustomer; // the customer who is logged in
    private boolean exitRequested = false; // set when the user chooses Exit

    public OptionMenu(Bank bank, Scanner input) {
        this.bank = bank;
        this.input = input;
    }

    // Handles the login process (was getLogin)
    public void start() {
        boolean keepRunning = true; // was the hidden flag x = 1 / x = 2
        exitRequested = false;
        do {
            int customerNumber = 0; // was cn
            int pin = 0;            // was pn
            try {
                System.out.println("Welcome to ATM");
                System.out.println("Enter your Customer Number");
                customerNumber = input.nextInt();

                System.out.println("Enter your PIN Number");
                pin = input.nextInt();
            }
            catch (Exception e) {
                // Handles non-numeric input
                System.out.println("\nInvalid Characters Only Numbers Allowed\n" + e);
                keepRunning = false; // Prevents loop continuation on error
            }

            // The Bank facade checks the login and returns that customer
            currentCustomer = bank.login(customerNumber, pin);
            if (currentCustomer != null) {
                System.out.println("Hello, " + currentCustomer.getName() + "!");
                showAccountTypeMenu();
            }
            else {
                System.out.println("\nWrong Customer Number or Wrong PIN Number\n\n");
            }
        } while (keepRunning && !exitRequested); // Bug 3 fix: Exit now ends the program
    }

    // Account type menu (was getAccountType). Strategy: each option is a MenuAction
    public void showAccountTypeMenu() {
        Map<Integer, MenuAction> actions = new HashMap<>();
        actions.put(1, () -> showAccountMenu(currentCustomer.getChecking()));
        actions.put(2, () -> showAccountMenu(currentCustomer.getSavings()));
        actions.put(3, () -> {
            System.out.println(GOODBYE);
            exitRequested = true; // Bug 3 fix: remember that the user chose Exit
            return false;
        });

        boolean showAgain = true;
        while (showAgain) {
            System.out.println("Select Account Type you want to Access");
            System.out.println("Type 1 - Checking Account");
            System.out.println("Type 2 - Savings Account");
            System.out.println("Type 3 - Exit");

            MenuAction action = actions.get(input.nextInt());
            if (action == null) {
                System.out.println(INVALID_CHOICE); // Invalid input: show this menu again
            } else {
                showAgain = action.run();
            }
        }
    }

    /**
     * One menu for any account type (replaced getChecking() and getSaving()).
     *
     * @return true to go back to the account type menu, false on Exit
     */
    public boolean showAccountMenu(BankAccount account) {
        Map<Integer, MenuAction> actions = new HashMap<>();
        actions.put(1, () -> {
            showBalance(account);
            return true;
        });
        actions.put(2, () -> {
            promptWithdraw(account);
            return true;
        });
        actions.put(3, () -> {
            promptDeposit(account);
            return true;
        });
        actions.put(4, () -> {
            System.out.println(GOODBYE);
            exitRequested = true; // Bug 3 fix: remember that the user chose Exit
            return false;
        });

        while (true) {
            System.out.println(account.getName() + " Account");
            System.out.println("Type 1 - View Balance");
            System.out.println("Type 2 - Withdraw Money");
            System.out.println("Type 3 - Deposit Funds");
            System.out.println("Type 4 - Exit");

            MenuAction action = actions.get(input.nextInt());
            if (action != null) {
                return action.run();
            }
            System.out.println(INVALID_CHOICE); // Invalid input: show this same menu again
        }
    }

    // Move Method: one place that prints a balance (was repeated in every menu and prompt)
    private void showBalance(BankAccount account) {
        System.out.println(account.getName() + " Account Balance: " + MONEY.format(account.getBalance()));
    }

    private void showNewBalance(BankAccount account) {
        System.out.println("New " + account.getName() + " Account Balance: " + MONEY.format(account.getBalance()));
    }

    // Withdraw prompt for any account type (was getWithdrawInput)
    public void promptWithdraw(BankAccount account) {
        showBalance(account);
        System.out.print("Amount to withdraw from " + account.getName() + " Account: ");
        double amount = input.nextDouble();

        switch (account.withdraw(amount)) {
            case INVALID_AMOUNT:
                System.out.println("Invalid amount. Please enter a positive number.");
                break;
            case INSUFFICIENT_FUNDS:
                System.out.println("Not enough funds.");
                break;
            case OK:
                showNewBalance(account);
                break;
        }
    }

    // Deposit prompt for any account type (was getDepositInput)
    public void promptDeposit(BankAccount account) {
        showBalance(account);
        System.out.print("Amount to deposit to " + account.getName() + " Account: ");
        double amount = input.nextDouble();

        if (account.deposit(amount) == BankAccount.Result.INVALID_AMOUNT) {
            System.out.println("Invalid amount. Please enter a positive number.");
        } else {
            showNewBalance(account);
        }
    }
}
