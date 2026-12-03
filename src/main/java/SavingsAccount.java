/** A savings account. Uses the default withdraw rule from BankAccount. */
public class SavingsAccount extends BankAccount {

    @Override
    public String getName() {
        return "Savings";
    }
}
