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
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * Sanity checks for Part B (Questions 7 - 10): each test runs the program of one riddle,
 * and looks at what it prints.
 *
 * These tests only check the output. They cannot check that you changed only what you are
 * allowed to change: this is checked when we grade.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RiddlesTest {

    private static final String PACKAGE = "il.ac.tau.cs.software1.riddle.";

    /*
     * Runs the main method of the given class with the given arguments,
     * and returns the lines that it printed.
     *
     * The class is looked up by its name while the test runs (instead of simply writing
     * B.main(...)), so that this file compiles also when a riddle does not compile yet.
     */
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
            throw e.getCause(); // the exception that the riddle itself threw
        } finally {
            System.out.flush();
            System.setOut(console);
        }
        return printed.toString().lines().toList();
    }

    @Test
    @Order(7)
    void q7_riddleA() throws Throwable {
        assertEquals(List.of("B", "A1", "15", "A2"), linesPrintedBy("a.B", "15"));
        assertEquals(List.of("B", "A1", "2026", "A2"), linesPrintedBy("a.B", "2026"));
    }

    @Test
    @Order(8)
    void q8_riddleB() throws Throwable {
        assertEquals(List.of("hello", "***", "world", "***", "bye"),
                linesPrintedBy("b.C", "hello", "world", "bye"));
    }

    @Test
    @Order(9)
    void q9_riddleC() throws Throwable {
        List<String> lines = linesPrintedBy("c.B");

        assertFalse(lines.isEmpty(), "nothing was printed");
        assertEquals("success!", lines.get(lines.size() - 1), "the last line that was printed");
    }

    @Test
    @Order(10)
    void q10_riddleD() throws Throwable {
        assertEquals(List.of("210"), linesPrintedBy("d.A"));
    }
}
