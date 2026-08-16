package parking;

import java.lang.annotation.Retention;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Supplier;

/**
 * A minimal test runner, no JUnit dependency. Reflects over test
 * classes looking for public void methods annotated with @Test,
 * running each one and catching failures without letting one test's
 * exception stop the rest from running.
 *
 * Went this route instead of pulling in JUnit specifically so this
 * project has zero external dependencies, clone it and `javac` is all
 * you need, nothing to download, nothing that can go stale.
 */
public class TestRunner {

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @interface Test {
    }

    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void assertEquals(Object expected, Object actual, String message) {
        boolean equal = Objects.equals(expected, actual);
        if (!equal) {
            throw new AssertionError(
                String.format("%s%nExpected: %s%nActual:   %s", message, expected, actual)
            );
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    public static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return; // correctly threw the expected type
            }
            throw new AssertionError(String.format(
                "%s%nExpected %s but got %s", message, expectedType.getSimpleName(), t.getClass().getSimpleName()
            ));
        }
        throw new AssertionError(String.format("%s%nExpected %s but nothing was thrown", message, expectedType.getSimpleName()));
    }

    public static void runSuite(Class<?> testClass) {
        System.out.println("\n=== " + testClass.getSimpleName() + " ===");
        try {
            Object instance = testClass.getDeclaredConstructor().newInstance();
            for (Method method : testClass.getDeclaredMethods()) {
                if (method.isAnnotationPresent(Test.class)) {
                    runOne(instance, method);
                }
            }
        } catch (ReflectiveOperationException e) {
            System.out.println("Could not instantiate test class: " + e);
        }
    }

    private static void runOne(Object instance, Method method) {
        try {
            method.invoke(instance);
            passed++;
            System.out.println("  PASS  " + method.getName());
        } catch (Exception e) {
            failed++;
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            failures.add(method.getDeclaringClass().getSimpleName() + "." + method.getName() + ": " + cause.getMessage());
            System.out.println("  FAIL  " + method.getName() + " -> " + cause.getMessage());
        }
    }

    public static void printSummary() {
        System.out.println("\n=== Summary ===");
        System.out.println((passed + failed) + " tests, " + passed + " passed, " + failed + " failed");
        if (!failures.isEmpty()) {
            System.out.println("\nFailures:");
            for (String f : failures) {
                System.out.println("  - " + f);
            }
            System.exit(1); // non-zero exit so this fails CI if it's ever wired up
        }
    }
}
