import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;

@Timeout(5)
@ResourceLock("SYSTEM_IN")
@ResourceLock("SYSTEM_OUT")
class ATMTest {
    @Test
    void mainAcceptsLoginAndExitsNormally() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ByteArrayInputStream input = new ByteArrayInputStream(
                    "952141\n191904\n3\n".getBytes(StandardCharsets.UTF_8));
                PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(input);
            System.setOut(captured);
            ATM.main(new String[0]);
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Enter your Customer Number"));
        assertTrue(text.contains("Enter your PIN Number"));
        assertTrue(text.contains("Hello, John Smith!"));
        assertTrue(text.contains("Thank you for using ATM, BYE"));
        assertFalse(text.contains("Invalid Characters"));
    }
}
