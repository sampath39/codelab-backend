package com.testmoz.backend.controllers;

import com.testmoz.backend.models.Question;
import com.testmoz.backend.repositories.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/questions")
public class QuestionController {

    @Autowired
    private QuestionRepository questionRepository;

    @GetMapping
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestionById(@PathVariable Long id) {
        return questionRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createQuestion(@RequestHeader(value = "X-Admin-Password", required = false) String password, @RequestBody Question question) {
        // Simple admin password check
        if (!"admin123".equals(password)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid Admin Password");
        }

        if (question.getTestCases() != null) {
            question.getTestCases().forEach(tc -> tc.setQuestion(question));
        }
        return ResponseEntity.ok(questionRepository.save(question));
    }
}
