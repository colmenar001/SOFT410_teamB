import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;

/**
 * Behavior tests (T6 to T9) that drive the whole menu with scripted input.
 * Possible because OptionMenu now receives one injected Scanner.
 * Valid sessions end with Exit; finite input and a timeout bound every test.
 */
@Timeout(5)
@ResourceLock("SYSTEM_OUT")
class MenuBehaviorTest {

    /** Runs the ATM with the given lines typed in and returns everything it printed. */
    private String runWithInput(String... lines) {
        return runWithInput(new Bank(), lines);
    }

    /** Same as above, but uses the given Bank so two runs can share the same customers. */
    private String runWithInput(Bank bank, String... lines) {
        String script = String.join("\n", lines) + "\n";
        PrintStream originalOut = System.out;
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(printed, true, StandardCharsets.UTF_8);
                Scanner input = new Scanner(script).useLocale(Locale.US)) {
            System.setOut(captured);
            new OptionMenu(bank, input).start();
        } finally {
            System.setOut(originalOut);
        }
        return printed.toString(StandardCharsets.UTF_8);
    }

    /** T6: a valid login opens the account type menu. */
    @Test
    void validLoginOpensAccountTypeMenu() {
        String out = runWithInput("952141", "191904", "3");
        assertTrue(out.contains("Hello, John Smith!"));
        assertTrue(out.contains("Select Account Type you want to Access"));
    }

    /** T6: a wrong PIN shows an error and asks to log in again. */
    @Test
    void wrongPinShowsErrorAndReprompts() {
        String out = runWithInput("952141", "1111", "952141", "191904", "3");
        assertTrue(out.contains("Wrong Customer Number or Wrong PIN Number"));
        assertEquals(2, out.split("Welcome to ATM", -1).length - 1);
        assertTrue(out.contains("Hello, John Smith!"));
        assertFalse(out.contains("Invalid Characters"));
    }

    @Test
    void unknownCustomerCanRetryWithValidCredentials() {
        String out = runWithInput("123456", "191904", "989947", "717976", "3");
        assertTrue(out.contains("Wrong Customer Number or Wrong PIN Number"));
        assertTrue(out.contains("Hello, Maria Lopez!"));
        assertEquals(2, out.split("Welcome to ATM", -1).length - 1);
        assertFalse(out.contains("Invalid Characters"));
    }

    /** T7 (bug 1): customer B does not see customer A's deposit (same Bank, two sessions). */
    @Test
    void customersDoNotShareBalances() {
        Bank bank = new Bank();
        String first = runWithInput(bank, "952141", "191904", "1", "3", "100", "3");  // A deposits $100, exits
        String second = runWithInput(bank, "989947", "717976", "1", "1", "3");        // B views Checking, exits
        assertTrue(first.contains("New Checking Account Balance: $100.00"));
        assertTrue(second.contains("Hello, Maria Lopez!"));
        assertTrue(second.contains("Checking Account Balance: $0.00"));
    }

    /** T8 (bug 2): an invalid choice in Savings shows the Savings menu again. */
    @Test
    void invalidChoiceInSavingsStaysInSavings() {
        String out = runWithInput("952141", "191904", "2", "9", "4");
        int invalid = out.indexOf("Invalid Choice");
        assertTrue(invalid > 0);
        String after = out.substring(invalid);
        assertTrue(after.contains("Savings Account\nType 1 - View Balance"));
        assertFalse(after.contains("Checking Account\nType 1 - View Balance"));
    }

    /** Bug 4: an invalid account type shows the account type menu again instead of logging out. */
    @Test
    void invalidAccountTypeShowsMenuAgain() {
        String out = runWithInput("952141", "191904", "7", "3");
        int invalid = out.indexOf("Invalid Choice");
        String after = out.substring(invalid);
        assertTrue(after.contains("Select Account Type"));
        assertFalse(after.contains("Welcome to ATM")); // never sent back to login
    }

    /** T9 (bug 3): choosing Exit at the account type menu ends the program. */
    @Test
    void exitFromAccountTypeMenuEndsProgram() {
        String out = runWithInput("952141", "191904", "3", "989947", "717976");
        int bye = out.indexOf("Thank you for using ATM, BYE");
        assertTrue(bye > 0);
        assertFalse(out.substring(bye).contains("Welcome to ATM")); // no new login prompt
        assertFalse(out.contains("Hello, Maria Lopez!"));           // extra input is never read
    }

    /** T9 (bug 3): choosing Exit inside an account menu also ends the program. */
    @Test
    void exitFromAccountMenuEndsProgram() {
        String out = runWithInput("952141", "191904", "1", "4", "989947", "717976");
        int bye = out.indexOf("Thank you for using ATM, BYE");
        assertTrue(bye > 0);
        assertFalse(out.substring(bye).contains("Welcome to ATM"));
    }
}
