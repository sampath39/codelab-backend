package com.testmoz.backend.dto;

public class FailedTest {
    private String expected;
    private String actual;
    private boolean isPrivate;
    private Long testCaseId;

    public FailedTest() {}

    public FailedTest(String expected, String actual, boolean isPrivate, Long testCaseId) {
        this.expected = expected;
        this.actual = actual;
        this.isPrivate = isPrivate;
        this.testCaseId = testCaseId;
    }

    public String getExpected() { return expected; }
    public void setExpected(String expected) { this.expected = expected; }

    public String getActual() { return actual; }
    public void setActual(String actual) { this.actual = actual; }

    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean aPrivate) { isPrivate = aPrivate; }

    public Long getTestCaseId() { return testCaseId; }
    public void setTestCaseId(Long testCaseId) { this.testCaseId = testCaseId; }
}
