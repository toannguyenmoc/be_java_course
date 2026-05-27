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

import com.course.request.QuestionRequest;
import com.course.service.iface.IQuestionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    
    @Autowired
    private IQuestionService questionService;
    
    @GetMapping
    public ResponseEntity<?> getAllQuestions(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "content", required = false) String content,
            @RequestParam(name = "status", required = false) Boolean status,
            @RequestParam(name = "quizId", required = false) Integer quizId,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            Pageable pageable) {
        return ResponseEntity.ok(questionService.findAll(pageable, keyword, title, content, status, quizId, accountId)); 
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getQuestionById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(questionService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<?> createQuestion(@RequestBody @Valid QuestionRequest req) {
        return ResponseEntity.ok(questionService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuestion(@PathVariable("id") Integer id, @RequestBody @Valid QuestionRequest req) {
        return ResponseEntity.ok(questionService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuestion(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(questionService.delete(id));
    }

}
