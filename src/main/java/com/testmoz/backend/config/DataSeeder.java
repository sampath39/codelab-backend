package com.testmoz.backend.config;

import com.testmoz.backend.models.Question;
import com.testmoz.backend.models.TestCase;
import com.testmoz.backend.repositories.QuestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(QuestionRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Question q1 = new Question();
                q1.setTitle("Two Sum");
                q1.setDescription("Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.");
                q1.setConstraints("2 <= nums.length <= 10^4\\n-10^9 <= nums[i] <= 10^9");
                q1.setSampleInput("[2,7,11,15]\\n9");
                q1.setSampleOutput("[0,1]");

                TestCase tc1 = new TestCase();
                tc1.setInputData("[2,7,11,15]\\n9");
                tc1.setExpectedOutput("[0,1]");
                tc1.setQuestion(q1);

                TestCase tc2 = new TestCase();
                tc2.setInputData("[3,2,4]\\n6");
                tc2.setExpectedOutput("[1,2]");
                tc2.setQuestion(q1);

                q1.setTestCases(List.of(tc1, tc2));

                repository.save(q1);

                Question q2 = new Question();
                q2.setTitle("Hello World");
                q2.setDescription("Write a program that prints 'Hello World'.");
                q2.setConstraints("None");
                q2.setSampleInput("");
                q2.setSampleOutput("Hello World");

                TestCase tc3 = new TestCase();
                tc3.setInputData("");
                tc3.setExpectedOutput("Hello World");
                tc3.setQuestion(q2);

                q2.setTestCases(List.of(tc3));

                repository.save(q2);
            }
        };
    }
}
