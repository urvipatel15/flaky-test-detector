package com.urvi.flaky.report;

import com.urvi.flaky.model.FlakyTestSummary;
import com.urvi.flaky.model.TestResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorTest {

    private final ReportGenerator reporter = new ReportGenerator();

    @Test
    void consoleReportContainsFlakyTestId() {
        FlakyTestSummary flaky = FlakyTestSummary.from("com.example.MyTest#slowTest",
                List.of(TestResult.pass("id", 1, 10), TestResult.fail("id", 2, "timeout", 200)), 1);

        String report = reporter.generateConsoleReport(List.of(flaky));

        assertTrue(report.contains("com.example.MyTest#slowTest"));
        assertTrue(report.contains("Flaky detected : 1"));
    }

    @Test
    void csvReportHasHeaderAndRow() {
        FlakyTestSummary summary = FlakyTestSummary.from("T#m",
                List.of(TestResult.pass("T#m", 1, 5), TestResult.pass("T#m", 2, 5)), 1);

        String csv = reporter.generateCsvReport(List.of(summary));

        assertTrue(csv.startsWith("testId,"));
        assertTrue(csv.contains("T#m"));
        assertTrue(csv.contains("false"));
    }

    @Test
    void noFlakyMessageWhenAllStable() {
        FlakyTestSummary stable = FlakyTestSummary.from("T#m",
                List.of(TestResult.pass("T#m", 1, 5), TestResult.pass("T#m", 2, 5)), 1);

        String report = reporter.generateConsoleReport(List.of(stable));

        assertTrue(report.contains("No flaky tests detected"));
    }
}
