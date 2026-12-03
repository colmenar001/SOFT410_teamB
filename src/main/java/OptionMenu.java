import java.text.DecimalFormat; // Import for formatting balance outputs as currency
import java.util.HashMap; // Import for the option-number -> MenuAction lookup
import java.util.Map;
import java.util.Scanner; // Import for capturing user input from the console

public class OptionMenu {

    Scanner menuInput = new Scanner(System.in); // Scanner object for reading user input
    DecimalFormat moneyFormat = new DecimalFormat("'$'###,##0.00"); // Currency formatter

    // Facade: the menu has a Bank instead of being an Account (composition)
    private final Bank bank;
    private Customer currentCustomer; // the customer who is logged in

    public OptionMenu(Bank bank) {
        this.bank = bank;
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

            // Move Method: the Bank facade checks the login and returns that customer
            currentCustomer = bank.login(cn, pn);
            if (currentCustomer != null) {
                System.out.println("Hello, " + currentCustomer.getName() + "!");
                getAccountType(); // Proceed to account menu
            }
            else {
                System.out.println("\nWrong Customer Number or Wrong PIN Number\n\n");
            }
        } while (x == 1); // Loop continues until valid login or exception
    }

    // Displays account type options (Strategy: each option is a MenuAction)
    public void getAccountType() {
        Map<Integer, MenuAction> actions = new HashMap<>();
        actions.put(1, () -> accountMenu(currentCustomer.getChecking()));
        actions.put(2, () -> accountMenu(currentCustomer.getSaving()));
        actions.put(3, () -> {
            System.out.println("Thank you for using ATM, BYE\n"); // Exit message
            return false;
        });

        boolean showAgain = true;
        while (showAgain) {
            System.out.println("Select Account Type you want to Access");
            System.out.println("Type 1 - Checking Account");
            System.out.println("Type 2 - Savings Account");
            System.out.println("Type 3 - Exit");

            MenuAction action = actions.get(menuInput.nextInt());
            if (action == null) {
                System.out.println("\n Invalid Choice \n"); // Invalid input: show this menu again
            } else {
                showAgain = action.run();
            }
        }
    }

    /**
     * One menu for any account type. Replaces the duplicated getChecking()
     * and getSaving() methods (Extract Method + Strategy).
     *
     * @return true to go back to the account type menu, false on Exit
     */
    public boolean accountMenu(BankAccount account) {
        String name = account.getName();

        Map<Integer, MenuAction> actions = new HashMap<>();
        actions.put(1, () -> {
            System.out.println(name + " Account Balance: " + moneyFormat.format(account.getBalance()));
            return true;
        });
        actions.put(2, () -> {
            getWithdrawInput(account);
            return true;
        });
        actions.put(3, () -> {
            getDepositInput(account);
            return true;
        });
        actions.put(4, () -> {
            System.out.println("Thank you for using ATM, Bye"); // Exit message
            return false;
        });

        while (true) {
            System.out.println(name + " Account");
            System.out.println("Type 1 - View Balance");
            System.out.println("Type 2 - Withdraw Money");
            System.out.println("Type 3 - Deposit Funds");
            System.out.println("Type 4 - Exit");

            MenuAction action = actions.get(menuInput.nextInt());
            if (action != null) {
                return action.run();
            }
            System.out.println("\nInvalid Choice\n"); // Invalid input: show this same menu again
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
