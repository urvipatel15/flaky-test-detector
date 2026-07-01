package com.urvi.flaky.model;

import java.util.List;

public record FlakyTestSummary(
        String testId,
        int totalRuns,
        int passCount,
        int failCount,
        boolean isFlaky,
        List<String> failureMessages,
        double avgDurationMs
) {
    public double failureRate() {
        return totalRuns == 0 ? 0.0 : (double) failCount / totalRuns * 100;
    }

    public static FlakyTestSummary from(String testId, List<TestResult> results, int flakyThreshold) {
        int passes = (int) results.stream().filter(TestResult::passed).count();
        int fails = results.size() - passes;
        boolean flaky = passes > 0 && fails > 0 && fails >= flakyThreshold;
        List<String> messages = results.stream()
                .filter(r -> !r.passed() && r.failureMessage() != null)
                .map(TestResult::failureMessage)
                .distinct()
                .toList();
        double avgMs = results.stream().mapToLong(TestResult::durationMs).average().orElse(0);
        return new FlakyTestSummary(testId, results.size(), passes, fails, flaky, messages, avgMs);
    }
}
