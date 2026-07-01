package com.urvi.flaky.core;

import com.urvi.flaky.model.FlakyTestSummary;
import com.urvi.flaky.model.TestResult;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FlakyDetector {

    private final TestRunner runner;
    private final int runs;
    private final int flakyThreshold;

    public FlakyDetector(int runs, int flakyThreshold) {
        this.runner = new TestRunner();
        this.runs = runs;
        this.flakyThreshold = flakyThreshold;
    }

    public List<FlakyTestSummary> analyse(String className, List<String> methodNames) {
        return methodNames.stream()
                .map(method -> {
                    List<TestResult> results = runner.runTest(className, method, runs);
                    return FlakyTestSummary.from(className + "#" + method, results, flakyThreshold);
                })
                .collect(Collectors.toList());
    }

    public List<FlakyTestSummary> analyseResults(Map<String, List<TestResult>> resultsByTest) {
        return resultsByTest.entrySet().stream()
                .map(e -> FlakyTestSummary.from(e.getKey(), e.getValue(), flakyThreshold))
                .collect(Collectors.toList());
    }
}
