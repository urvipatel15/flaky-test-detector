package com.urvi.flaky.model;

import java.time.Instant;

public record TestResult(
        String testId,
        int runNumber,
        boolean passed,
        String failureMessage,
        long durationMs,
        Instant timestamp
) {
    public static TestResult pass(String testId, int runNumber, long durationMs) {
        return new TestResult(testId, runNumber, true, null, durationMs, Instant.now());
    }

    public static TestResult fail(String testId, int runNumber, String message, long durationMs) {
        return new TestResult(testId, runNumber, false, message, durationMs, Instant.now());
    }
}
