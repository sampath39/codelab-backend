package com.testmoz.backend.dto;

import java.util.List;

public class SubmitResponse {
    private Long submissionId;
    private String status;
    private int testCasesPassed;
    private int totalTestCases;

    private String output;
    private String error;
    private List<FailedTest> failedTests;

    public SubmitResponse() {}

    public SubmitResponse(Long submissionId, String status, int testCasesPassed, int totalTestCases, String output, String error, List<FailedTest> failedTests) {
        this.submissionId = submissionId;
        this.status = status;
        this.testCasesPassed = testCasesPassed;
        this.totalTestCases = totalTestCases;
        this.output = output;
        this.error = error;
        this.failedTests = failedTests;
    }

    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTestCasesPassed() { return testCasesPassed; }
    public void setTestCasesPassed(int testCasesPassed) { this.testCasesPassed = testCasesPassed; }

    public int getTotalTestCases() { return totalTestCases; }
    public void setTotalTestCases(int totalTestCases) { this.totalTestCases = totalTestCases; }

    public String getOutput() { return output; }
    public void setOutput(String output) { this.output = output; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public List<FailedTest> getFailedTests() { return failedTests; }
    public void setFailedTests(List<FailedTest> failedTests) { this.failedTests = failedTests; }
}
