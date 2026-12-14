package il.ac.tau.cs.software1.riddle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * More inputs for the riddles of Part B (Questions 7 - 10). Like RiddlesTest, these only look
 * at the output: they cannot check that only the allowed code was changed.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class RiddlesEdgeCasesTest {

    private static final String PACKAGE = "il.ac.tau.cs.software1.riddle.";

    // Same idea as in RiddlesTest: the class is looked up by name so this file compiles
    // even if a riddle does not
    private static List<String> linesPrintedBy(String className, String... args) throws Throwable {
        Class<?> program;
        try {
            program = Class.forName(PACKAGE + className);
        } catch (ClassNotFoundException e) {
            return fail("Riddle " + className.charAt(0) + " does not compile yet");
        }
        Method main = program.getMethod("main", String[].class);

        PrintStream console = System.out;
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        System.setOut(new PrintStream(printed));
        try {
            main.invoke(null, (Object) args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        } finally {
            System.out.flush();
            System.setOut(console);
        }
        return printed.toString().lines().toList();
    }

    // ------------------------------------------------------------ Question 7

    @Test
    void q7_riddleAWithZeroAndNegativeNumbers() throws Throwable {
        assertEquals(List.of("B", "A1", "0", "A2"), linesPrintedBy("a.B", "0"));
        assertEquals(List.of("B", "A1", "-1", "A2"), linesPrintedBy("a.B", "-1"));
        assertEquals(List.of("B", "A1", "-7", "A2"), linesPrintedBy("a.B", "-7"));
    }

    @Test
    void q7_riddleAWithTheExtremeIntegers() throws Throwable {
        assertEquals(List.of("B", "A1", "2147483647", "A2"),
                linesPrintedBy("a.B", String.valueOf(Integer.MAX_VALUE)));
        assertEquals(List.of("B", "A1", "-2147483648", "A2"),
                linesPrintedBy("a.B", String.valueOf(Integer.MIN_VALUE)));
    }

    // ------------------------------------------------------------ Question 8

    @Test
    void q8_riddleBPrintsTheArgumentsInTheirOrder() throws Throwable {
        assertEquals(List.of("z", "***", "y", "***", "x"), linesPrintedBy("b.C", "z", "y", "x"));
        assertEquals(List.of("1", "***", "22", "***", "333"), linesPrintedBy("b.C", "1", "22", "333"));
    }

    @Test
    void q8_riddleBWithEqualArguments() throws Throwable {
        assertEquals(List.of("same", "***", "same", "***", "same"),
                linesPrintedBy("b.C", "same", "same", "same"));
    }

    @Test
    void q8_riddleBWithArgumentsThatContainSpacesAndAsterisks() throws Throwable {
        assertEquals(List.of("hello world", "***", "***", "***", "a b c"),
                linesPrintedBy("b.C", "hello world", "***", "a b c"));
    }

    // ------------------------------------------------------------ Question 9

    @Test
    void q9_riddleCSucceedsEveryTimeItRuns() throws Throwable {
        // A has a static field: running the program again in the same JVM must still succeed
        for (int run = 0; run < 3; run++) {
            List<String> lines = linesPrintedBy("c.B");
            assertFalse(lines.isEmpty(), "nothing was printed");
            assertEquals("success!", lines.get(lines.size() - 1), "the last line, run " + run);
        }
    }

    // ------------------------------------------------------------ Question 10

    @Test
    void q10_riddleDPrintsExactly210EveryTimeItRuns() throws Throwable {
        for (int run = 0; run < 3; run++) {
            assertEquals(List.of("210"), linesPrintedBy("d.A"), "run " + run);
        }
    }
}
