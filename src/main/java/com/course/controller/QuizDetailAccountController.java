package com.course.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.request.QuizDetailAccountRequest;
import com.course.service.iface.IQuizDetailAccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/quiz-detail-accounts")
public class QuizDetailAccountController {
    
    @Autowired
    private IQuizDetailAccountService quizDetailAccountService;
    
    @GetMapping
    public ResponseEntity<?> getAllQuizDetailAccounts(
            @RequestParam(name = "answers", required = false) String answers,
            @RequestParam(name = "result", required = false) Boolean result,
            @RequestParam(name = "questionId", required = false) Integer questionId,
            @RequestParam(name = "quizAccountId", required = false) Integer quizAccountId,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            Pageable pageable) {
        return ResponseEntity.ok(quizDetailAccountService.findAll(pageable, answers, result, questionId, quizAccountId, accountId)); 
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getQuizDetailAccountById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(quizDetailAccountService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<?> createQuizDetailAccount(@RequestBody @Valid QuizDetailAccountRequest req) {
        return ResponseEntity.ok(quizDetailAccountService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuizDetailAccount(@PathVariable("id") Integer id, @RequestBody @Valid QuizDetailAccountRequest req) {
        return ResponseEntity.ok(quizDetailAccountService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuizDetailAccount(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(quizDetailAccountService.delete(id));
    }
}
