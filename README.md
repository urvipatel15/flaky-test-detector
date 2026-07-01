# Flaky Test Detector

A Java/Maven tool that detects flaky tests by running them multiple times and analysing pass/fail patterns.

## How it works

A test is considered **flaky** if it both passes and fails across repeated runs. The detector:

1. Runs each specified test method N times using the JUnit Platform Launcher
2. Collects pass/fail outcomes and timings per run
3. Flags a test as flaky when it has at least one pass **and** at least one failure
4. Generates a console report (and optionally CSV) with failure rates and error messages

## Project structure

```
src/main/java/com/urvi/flaky/
├── model/
│   ├── TestResult.java          # Single run outcome
│   └── FlakyTestSummary.java    # Aggregated analysis per test
├── core/
│   ├── TestRunner.java          # JUnit Platform execution engine
│   └── FlakyDetector.java       # Orchestrates runs and analysis
├── report/
│   └── ReportGenerator.java     # Console + CSV report output
└── cli/
    └── FlakyDetectorCLI.java    # Main entry point
```

## Build

```bash
mvn clean package
```

Produces `target/flaky-test-detector-1.0.0-all.jar` (fat jar with all dependencies).

## Usage

### CLI

```bash
java -jar target/flaky-test-detector-1.0.0-all.jar \
  com.example.MyTestClass \
  10 \
  myTestMethod anotherMethod
```

Arguments: `<FullClassName> <numberOfRuns> <method1> [method2 ...]`

Exit code `0` = no flaky tests, `1` = flaky tests found (CI-friendly).

### Programmatic API

```java
FlakyDetector detector = new FlakyDetector(10, 1); // 10 runs, flag if ≥1 failure
List<FlakyTestSummary> summaries = detector.analyse(
    "com.example.MyTest",
    List.of("testLogin", "testSearch")
);

new ReportGenerator().generateConsoleReport(summaries);
```

## Sample output

```
========================================
       FLAKY TEST DETECTION REPORT
========================================

Tests analysed : 2
Flaky detected : 1

FLAKY TESTS:
------------
  ✗ com.example.MyTest#testLogin
    Runs: 10 | Pass: 7 | Fail: 3 | Failure rate: 30.0%
    Avg duration: 245 ms
    Failure messages:
      - Connection timed out

STABLE TESTS:
-------------
  ✓ com.example.MyTest#testSearch (0.0% failure rate)
```

## Requirements

- Java 17+
- Maven 3.8+
