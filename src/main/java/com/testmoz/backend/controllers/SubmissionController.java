package com.testmoz.backend.controllers;

import com.testmoz.backend.dto.FailedTest;
import com.testmoz.backend.dto.RunResponse;
import com.testmoz.backend.dto.SubmitRequest;
import com.testmoz.backend.dto.SubmitResponse;
import com.testmoz.backend.models.Question;
import com.testmoz.backend.models.Submission;
import com.testmoz.backend.models.TestCase;
import com.testmoz.backend.repositories.QuestionRepository;
import com.testmoz.backend.repositories.SubmissionRepository;
import com.testmoz.backend.repositories.TestCaseRepository;
import com.testmoz.backend.services.CodeExecutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/submissions")
public class SubmissionController {

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private CodeExecutionService codeExecutionService;

    @PostMapping
    public ResponseEntity<SubmitResponse> submitCode(@RequestBody SubmitRequest request) {
        List<TestCase> testCases = testCaseRepository.findByQuestionId(request.getQuestionId());
        
        int passedCount = 0;
        List<FailedTest> failedTests = new ArrayList<>();
        String lastOutput = "";
        String lastError = null;

        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            RunResponse runRes = codeExecutionService.execute(request.getCode(), request.getLanguage(), tc.getInputData());
            String actualOutput = runRes.getOutput().trim();
            lastOutput = actualOutput;
            lastError = runRes.getError();

            boolean isPassed = actualOutput.equals(tc.getExpectedOutput().trim());
            boolean isPrivate = i >= 3; // First 3 are public, others are private

            if (isPassed) {
                passedCount++;
            } else {
                failedTests.add(new FailedTest(tc.getExpectedOutput(), actualOutput, isPrivate, tc.getId()));
            }
        }

        Submission submission = new Submission();
        submission.setQuestionId(request.getQuestionId());
        submission.setCode(request.getCode());
        submission.setLanguage(request.getLanguage());
        submission.setTotalTestCases(testCases.size());
        submission.setTestCasesPassed(passedCount);
        submission.setStatus(passedCount == testCases.size() ? "PASSED" : "FAILED");
        
        submission = submissionRepository.save(submission);

        return ResponseEntity.ok(new SubmitResponse(
            submission.getId(),
            submission.getStatus(),
            submission.getTestCasesPassed(),
            submission.getTotalTestCases(),
            lastOutput,
            lastError,
            failedTests
        ));
    }

    @PostMapping("/run")
    public ResponseEntity<RunResponse> runCode(@RequestBody SubmitRequest request) {
        // Use sample input from the question if available
        String input = "";
        try {
            Question q = questionRepository.findById(request.getQuestionId()).orElse(null);
            if (q != null && q.getSampleInput() != null) {
                input = q.getSampleInput();
            }
        } catch (Exception ignored) {}

        RunResponse response = codeExecutionService.execute(request.getCode(), request.getLanguage(), input);
        return ResponseEntity.ok(response);
    }
}
