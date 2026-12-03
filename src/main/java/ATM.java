/**
 * Entry point of the ATM program.
 * Creates the Bank (facade) and gives it to the menu (composition).
 */
public class ATM {
    public static void main(String[] args) {
        OptionMenu options = new OptionMenu(new Bank());
        options.getLogin();
    }
}
