package com.urvi.flaky.report;

import com.urvi.flaky.model.FlakyTestSummary;

import java.util.List;

public class ReportGenerator {

    public String generateConsoleReport(List<FlakyTestSummary> summaries) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========================================\n");
        sb.append("       FLAKY TEST DETECTION REPORT      \n");
        sb.append("========================================\n\n");

        long flakyCount = summaries.stream().filter(FlakyTestSummary::isFlaky).count();
        sb.append(String.format("Tests analysed : %d%n", summaries.size()));
        sb.append(String.format("Flaky detected : %d%n%n", flakyCount));

        if (flakyCount == 0) {
            sb.append("✓ No flaky tests detected.\n");
        } else {
            sb.append("FLAKY TESTS:\n");
            sb.append("------------\n");
            summaries.stream().filter(FlakyTestSummary::isFlaky).forEach(s -> {
                sb.append(String.format("  ✗ %s%n", s.testId()));
                sb.append(String.format("    Runs: %d | Pass: %d | Fail: %d | Failure rate: %.1f%%%n",
                        s.totalRuns(), s.passCount(), s.failCount(), s.failureRate()));
                sb.append(String.format("    Avg duration: %.0f ms%n", s.avgDurationMs()));
                if (!s.failureMessages().isEmpty()) {
                    sb.append("    Failure messages:\n");
                    s.failureMessages().forEach(m -> sb.append("      - ").append(m).append("\n"));
                }
                sb.append("\n");
            });
        }

        sb.append("\nSTABLE TESTS:\n");
        sb.append("-------------\n");
        summaries.stream().filter(s -> !s.isFlaky()).forEach(s -> {
            String status = s.failCount() == 0 ? "PASS" : "CONSISTENTLY FAILING";
            sb.append(String.format("  %s  %s (%.1f%% failure rate)%n", status.equals("PASS") ? "✓" : "✗", s.testId(), s.failureRate()));
        });

        sb.append("\n========================================\n");
        return sb.toString();
    }

    public String generateCsvReport(List<FlakyTestSummary> summaries) {
        StringBuilder sb = new StringBuilder();
        sb.append("testId,totalRuns,passCount,failCount,failureRate,isFlaky,avgDurationMs\n");
        summaries.forEach(s -> sb.append(String.format("%s,%d,%d,%d,%.1f,%s,%.0f%n",
                s.testId(), s.totalRuns(), s.passCount(), s.failCount(),
                s.failureRate(), s.isFlaky(), s.avgDurationMs())));
        return sb.toString();
    }
}
