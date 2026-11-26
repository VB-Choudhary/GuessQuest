package test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Plain-Java Master Test Suite Runner.
 * Executes all unit and integration tests without external testing frameworks.
 * Outputs a clean summary report and exits with standard process status codes.
 */
public class TestRunner {

    private static class TestResult {
        final String name;
        final boolean passed;
        final long elapsedMillis;
        final String error;

        TestResult(String name, boolean passed, long elapsedMillis, String error) {
            this.name = name;
            this.passed = passed;
            this.elapsedMillis = elapsedMillis;
            this.error = error;
        }
    }

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("         GuessQuest Automated Verification Test Suite");
        System.out.println("           Roll No: 294 • Section C • Pure Java 21");
        System.out.println("===============================================================\n");

        Class<?>[] testClasses = {
                ScoreCalculatorTest.class,
                LeaderboardTest.class,
                NumberModeTest.class,
                WordModeTest.class,
                ValidatorTest.class,
                WordRepositoryTest.class,
                PersistenceTest.class,
                LobbyTest.class,
                NetworkLobbyIntegrationTest.class
        };

        List<TestResult> results = new ArrayList<>();
        long suiteStart = System.currentTimeMillis();

        for (Class<?> testClass : testClasses) {
            String testName = testClass.getSimpleName();
            System.out.println(">>> Executing: " + testName + "...");
            long start = System.currentTimeMillis();
            try {
                Method mainMethod = testClass.getMethod("main", String[].class);
                mainMethod.invoke(null, (Object) new String[]{});
                long elapsed = System.currentTimeMillis() - start;
                results.add(new TestResult(testName, true, elapsed, null));
                System.out.println("    [OK] " + testName + " finished in " + elapsed + " ms\n");
            } catch (Throwable t) {
                long elapsed = System.currentTimeMillis() - start;
                Throwable cause = t.getCause() != null ? t.getCause() : t;
                results.add(new TestResult(testName, false, elapsed, cause.getMessage()));
                System.err.println("    [FAILED] " + testName + ": " + cause.getMessage() + "\n");
            }
        }

        long totalElapsed = System.currentTimeMillis() - suiteStart;

        // Print Summary Table
        System.out.println("===============================================================");
        System.out.println(String.format(" %-30s | %-8s | %s", "TEST SUITE", "STATUS", "DURATION"));
        System.out.println("---------------------------------------------------------------");

        int passedCount = 0;
        int failedCount = 0;

        for (TestResult r : results) {
            String status = r.passed ? "PASS" : "FAIL";
            if (r.passed) passedCount++; else failedCount++;
            System.out.println(String.format(" %-30s | %-8s | %d ms", r.name, status, r.elapsedMillis));
        }

        System.out.println("===============================================================");
        System.out.println(String.format(" Total Suites: %d  |  Passed: %d  |  Failed: %d  |  Time: %d ms",
                results.size(), passedCount, failedCount, totalElapsed));
        System.out.println("===============================================================\n");

        if (failedCount > 0) {
            System.err.println("[BUILD VERIFICATION FAILED] One or more test suites failed.");
            System.exit(1);
        } else {
            System.out.println("[ALL TESTS PASSED] GuessQuest system verification 100% successful.");
            System.exit(0);
        }
    }
}
