package com.urvi.flaky.cli;

import com.urvi.flaky.core.FlakyDetector;
import com.urvi.flaky.model.FlakyTestSummary;
import com.urvi.flaky.report.ReportGenerator;

import java.util.Arrays;
import java.util.List;

/**
 * Usage: java -jar flaky-test-detector-all.jar <ClassName> <runs> <method1> [method2 ...]
 */
public class FlakyDetectorCLI {

    public static void main(String[] args) {
        if (args.length < 3) {
            System.err.println("Usage: FlakyDetectorCLI <FullClassName> <runs> <method1> [method2 ...]");
            System.exit(1);
        }

        String className = args[0];
        int runs;
        try {
            runs = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.err.println("'runs' must be an integer, got: " + args[1]);
            System.exit(1);
            return;
        }

        List<String> methods = Arrays.asList(args).subList(2, args.length);

        System.out.printf("Running %d methods in %s × %d times each...%n", methods.size(), className, runs);

        FlakyDetector detector = new FlakyDetector(runs, 1);
        List<FlakyTestSummary> summaries = detector.analyse(className, methods);

        ReportGenerator reporter = new ReportGenerator();
        System.out.println(reporter.generateConsoleReport(summaries));

        boolean hasFlaky = summaries.stream().anyMatch(FlakyTestSummary::isFlaky);
        System.exit(hasFlaky ? 1 : 0);
    }
}
