package com.urvi.flaky.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlakyTestSummaryTest {

    @Test
    void detectsFlakyWhenMixedResults() {
        List<TestResult> results = List.of(
                TestResult.pass("MyTest#foo", 1, 10),
                TestResult.fail("MyTest#foo", 2, "NPE", 12),
                TestResult.pass("MyTest#foo", 3, 9)
        );
        FlakyTestSummary summary = FlakyTestSummary.from("MyTest#foo", results, 1);

        assertTrue(summary.isFlaky());
        assertEquals(2, summary.passCount());
        assertEquals(1, summary.failCount());
    }

    @Test
    void notFlakyWhenAllPass() {
        List<TestResult> results = List.of(
                TestResult.pass("MyTest#bar", 1, 10),
                TestResult.pass("MyTest#bar", 2, 11)
        );
        FlakyTestSummary summary = FlakyTestSummary.from("MyTest#bar", results, 1);

        assertFalse(summary.isFlaky());
        assertEquals(0, summary.failCount());
    }

    @Test
    void notFlakyWhenAllFail() {
        List<TestResult> results = List.of(
                TestResult.fail("MyTest#baz", 1, "err", 10),
                TestResult.fail("MyTest#baz", 2, "err", 10)
        );
        FlakyTestSummary summary = FlakyTestSummary.from("MyTest#baz", results, 1);

        assertFalse(summary.isFlaky());
        assertEquals(0, summary.passCount());
    }

    @Test
    void failureRateCalculation() {
        List<TestResult> results = List.of(
                TestResult.pass("t", 1, 5),
                TestResult.fail("t", 2, "e", 5),
                TestResult.fail("t", 3, "e", 5),
                TestResult.fail("t", 4, "e", 5)
        );
        FlakyTestSummary summary = FlakyTestSummary.from("t", results, 1);

        assertEquals(75.0, summary.failureRate(), 0.01);
    }

    @Test
    void respectsFlakyThreshold() {
        List<TestResult> results = List.of(
                TestResult.pass("t", 1, 5),
                TestResult.fail("t", 2, "e", 5)
        );
        // threshold of 2 means at least 2 failures needed to be flagged flaky
        FlakyTestSummary summary = FlakyTestSummary.from("t", results, 2);
        assertFalse(summary.isFlaky());
    }
}
