import java.util.Scanner;

/**
 * Entry point of the ATM program.
 * Creates the Bank (facade) and one Scanner, and gives both to the menu.
 */
public class ATM {
    public static void main(String[] args) {
        OptionMenu menu = new OptionMenu(new Bank(), new Scanner(System.in));
        menu.start();
    }
}
