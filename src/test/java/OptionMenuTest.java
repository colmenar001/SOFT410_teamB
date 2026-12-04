import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@Timeout(5)
@ResourceLock("SYSTEM_OUT")
class OptionMenuTest {
    private PrintStream originalOut;
    private PrintStream capturedOut;
    private ByteArrayOutputStream output;
    private OptionMenu menu;
    private Bank bank;
    private Scanner input;

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        output = new ByteArrayOutputStream();
        capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8);
        System.setOut(capturedOut);
        bank = new Bank();
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
        capturedOut.close();
        if (input != null) {
            input.close();
        }
    }

    private void input(String text) {
        input = new Scanner(text).useLocale(Locale.US);
        menu = new OptionMenu(bank, input);
    }

    private String outputText() {
        return output.toString(StandardCharsets.UTF_8);
    }

    @ParameterizedTest
    @CsvSource({"Checking, 25.50", "Savings, 25.50", "Checking, 0", "Savings, -5"})
    void depositPromptReportsOutcomeAndBalance(String name, double amount) {
        BankAccount account = name.equals("Checking") ? new CheckingAccount() : new SavingsAccount();
        account.deposit(10);
        input(Double.toString(amount));
        menu.promptDeposit(account);
        assertEquals(amount > 0 ? 35.50 : 10.0, account.getBalance(), 1e-9);
        assertTrue(outputText().contains(amount > 0
                ? "New " + name + " Account Balance: $35.50"
                : "Invalid amount. Please enter a positive number."));
    }

    @ParameterizedTest
    @CsvSource({"Checking, 4, 6, New Checking Account Balance: $6.00",
            "Savings, 10, 0, New Savings Account Balance: $0.00",
            "Checking, 11, 10, Not enough funds.",
            "Savings, 0, 10, Invalid amount. Please enter a positive number.",
            "Checking, -2, 10, Invalid amount. Please enter a positive number."})
    void withdrawalPromptReportsOutcomeAndBalance(String name, double amount,
            double expectedBalance, String message) {
        BankAccount account = name.equals("Checking") ? new CheckingAccount() : new SavingsAccount();
        account.deposit(10);
        input(Double.toString(amount));
        menu.promptWithdraw(account);
        assertEquals(expectedBalance, account.getBalance(), 1e-9);
        assertTrue(outputText().contains(message));
    }

    @Test
    void menusRouteTransactionsToIndependentAccounts() {
        // Deposit checking 80, saving 30; withdraw checking 20, saving 5;
        // view each balance and finish through the account-type exit.
        input("952141 191904 1 3 80 2 3 30 1 2 20 2 2 5 1 1 2 1 3");
        menu.start();
        assertTrue(outputText().contains("Checking Account Balance: $60.00"));
        assertTrue(outputText().contains("Savings Account Balance: $25.00"));
        assertTrue(outputText().contains("Thank you for using ATM, BYE"));
    }

    @ParameterizedTest
    @CsvSource({"1 4", "2 4", "3"})
    void menuExitReturnsWithoutReadingAnotherLogin(String script) {
        // Leave another valid login unread; Exit must not start a second session.
        input("952141 191904 " + script + " 989947 717976");
        menu.start();
        assertTrue(outputText().contains("Thank you for using ATM"));
        assertEquals(989947, input.nextInt());
        assertEquals(1, outputText().split("Welcome to ATM", -1).length - 1);
        assertFalse(outputText().contains("Invalid Characters"));
        assertFalse(outputText().contains("Hello, Maria Lopez!"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "952141 abc"})
    void malformedLoginReturnsWithoutWaitingForMoreInput(String script) {
        input(script);
        menu.start();
        assertTrue(outputText().contains("Invalid Characters Only Numbers Allowed"));
        assertTrue(outputText().contains("Wrong Customer Number or Wrong PIN Number"));
    }

    @Test
    void invalidAccountTypeCanBeRetriedThenExited() {
        input("952141 191904 9 3");
        menu.start();
        assertTrue(outputText().contains("Invalid Choice"));
    }

    @Test
    void invalidCheckingChoiceCanBeRetriedThenExited() {
        input("9 4");
        menu.showAccountMenu(new CheckingAccount());
        assertTrue(outputText().contains("Invalid Choice"));
        assertTrue(outputText().contains("Thank you for using ATM"));
    }
}
