import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormatSymbols;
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

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        output = new ByteArrayOutputStream();
        capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8);
        System.setOut(capturedOut);
        menu = new OptionMenu();
        menu.moneyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.US));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
        capturedOut.close();
        // Do not close the original scanner: it wraps the real System.in.
        // Every action below replaces it with a finite in-memory scanner.
        menu.menuInput.close();
    }

    private void input(String text) {
        menu.menuInput = new Scanner(text).useLocale(Locale.US);
    }

    private String outputText() {
        return output.toString(StandardCharsets.UTF_8);
    }

    @ParameterizedTest
    @CsvSource({"Checking, 25.50", "Saving, 25.50", "Checking, 0", "Saving, -5"})
    void depositPromptReportsOutcomeAndBalance(String name, double amount) {
        BankAccount account = name.equals("Checking") ? new CheckingAccount() : new SavingAccount();
        account.deposit(10);
        input(Double.toString(amount));
        menu.getDepositInput(account);
        assertEquals(amount > 0 ? 35.50 : 10.0, account.getBalance(), 1e-9);
        assertTrue(outputText().contains(amount > 0
                ? "New " + name + " Account Balance: $35.50"
                : "Invalid amount. Please enter a positive number."));
    }

    @ParameterizedTest
    @CsvSource({"Checking, 4, 6, New Checking Account Balance: $6.00",
            "Saving, 10, 0, New Saving Account Balance: $0.00",
            "Checking, 11, 10, Not enough funds.",
            "Saving, 0, 10, Invalid amount. Please enter a positive number.",
            "Checking, -2, 10, Invalid amount. Please enter a positive number."})
    void withdrawalPromptReportsOutcomeAndBalance(String name, double amount,
            double expectedBalance, String message) {
        BankAccount account = name.equals("Checking") ? new CheckingAccount() : new SavingAccount();
        account.deposit(10);
        input(Double.toString(amount));
        menu.getWithdrawInput(account);
        assertEquals(expectedBalance, account.getBalance(), 1e-9);
        assertTrue(outputText().contains(message));
    }

    @Test
    void menusRouteTransactionsToIndependentAccounts() {
        // Deposit checking 80, saving 30; withdraw checking 20, saving 5;
        // view each balance and finish through the account-type exit.
        input("1 3 80 2 3 30 1 2 20 2 2 5 1 1 2 1 3");
        menu.getAccountType();
        assertTrue(outputText().contains("Checking Account Balance: $60.00"));
        assertTrue(outputText().contains("Saving Account Balance: $25.00"));
        assertTrue(outputText().contains("Thank you for using ATM, BYE"));
    }

    @ParameterizedTest
    @CsvSource({"1 4", "2 4", "3"})
    void menuExitReturnsWithoutFurtherInput(String script) {
        input(script);
        menu.getAccountType();
        assertTrue(outputText().contains("Thank you for using ATM"));
        assertTrue(!menu.menuInput.hasNext());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "952141 abc"})
    void malformedLoginReturnsWithoutWaitingForMoreInput(String script) {
        input(script);
        menu.getLogin();
        assertTrue(outputText().contains("Invalid Characters Only Numbers Allowed"));
        assertTrue(outputText().contains("Wrong Customer Number or Wrong PIN Number"));
    }

    @Test
    void invalidAccountTypeReturnsWithMessage() {
        input("9");
        menu.getAccountType();
        assertTrue(outputText().contains("Invalid Choice"));
    }

    @Test
    void invalidCheckingChoiceCanBeRetriedThenExited() {
        input("9 4");
        menu.getChecking();
        assertTrue(outputText().contains("Invalid Choice"));
        assertTrue(outputText().contains("Thank you for using ATM"));
    }
}
