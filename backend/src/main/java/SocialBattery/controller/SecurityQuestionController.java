package SocialBattery.controller;

import SocialBattery.dto.SecurityQuestionResponse;
import SocialBattery.repository.SecurityQuestionRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/security-questions")
public class SecurityQuestionController {

    private final SecurityQuestionRepository repository;

    public SecurityQuestionController(
            SecurityQuestionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<SecurityQuestionResponse> getAllQuestions() {

        return repository.findAll()
                .stream()
                .map(question -> new SecurityQuestionResponse(
                        question.getId(),
                        question.getQuestion()))
                .toList();
    }
}