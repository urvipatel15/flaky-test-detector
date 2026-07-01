package com.urvi.flaky.core;

import com.urvi.flaky.model.TestResult;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import java.util.ArrayList;
import java.util.List;

public class TestRunner {

    public List<TestResult> runTest(String className, String methodName, int runs) {
        List<TestResult> results = new ArrayList<>();
        for (int i = 1; i <= runs; i++) {
            results.add(executeSingle(className, methodName, i));
        }
        return results;
    }

    private TestResult executeSingle(String className, String methodName, int runNumber) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectMethod(className, methodName))
                .build();

        long start = System.currentTimeMillis();
        try {
            Launcher launcher = LauncherFactory.create();
            launcher.discover(request);
            launcher.execute(request, listener);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;
            return TestResult.fail(className + "#" + methodName, runNumber, e.getMessage(), duration);
        }

        long duration = System.currentTimeMillis() - start;
        TestExecutionSummary summary = listener.getSummary();
        String testId = className + "#" + methodName;

        if (summary.getTestsFailedCount() == 0) {
            return TestResult.pass(testId, runNumber, duration);
        }

        String message = summary.getFailures().stream()
                .map(f -> f.getException().getMessage())
                .findFirst()
                .orElse("Unknown failure");
        return TestResult.fail(testId, runNumber, message, duration);
    }
}
