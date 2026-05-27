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

import com.course.request.AnswerRequest;
import com.course.service.iface.IAnswerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {

    @Autowired
    private IAnswerService answerService;
    
    @GetMapping
    public ResponseEntity<?> getAllAnswers(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "correct", required = false) Boolean correct,
            @RequestParam(name = "questionId", required = false) Integer questionId,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            Pageable pageable) {
        return ResponseEntity.ok(answerService.findAll(pageable, title, correct, questionId, accountId)); 
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAnswerById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(answerService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<?> createAnswer(@RequestBody @Valid AnswerRequest req) {
        return ResponseEntity.ok(answerService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAnswer(@PathVariable("id") Integer id, @RequestBody @Valid AnswerRequest req) {
        return ResponseEntity.ok(answerService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAnswer(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(answerService.delete(id));
    }
}
