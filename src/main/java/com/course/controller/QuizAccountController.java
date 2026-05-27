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

import com.course.request.QuizAccountRequest;
import com.course.service.iface.IQuizAccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/quiz-accounts")
public class QuizAccountController {
    
    @Autowired
    private IQuizAccountService quizAccountService;
    
    @GetMapping
    public ResponseEntity<?> getAllQuizAccounts(
            @RequestParam(name = "totalCorrect", required = false) Integer totalCorrect,
            @RequestParam(name = "totalWrong", required = false) Integer totalWrong,
            @RequestParam(name = "completed", required = false) Boolean completed,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            @RequestParam(name = "quizId", required = false) Integer quizId,
            @RequestParam(name = "teacherAccountId", required = false) Integer teacherAccountId,
            @RequestParam(name = "studentAccountId", required = false) Integer studentAccountId,
            Pageable pageable) {
        return ResponseEntity.ok(quizAccountService.findAll(pageable, totalCorrect, totalWrong, completed, quizId, teacherAccountId, studentAccountId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getQuizAccountById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(quizAccountService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<?> createQuizAccount(@RequestBody @Valid QuizAccountRequest req) {
        return ResponseEntity.ok(quizAccountService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuizAccount(@PathVariable("id") Integer id, @RequestBody @Valid QuizAccountRequest req) {
        return ResponseEntity.ok(quizAccountService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuizAccount(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(quizAccountService.delete(id));
    }
}
