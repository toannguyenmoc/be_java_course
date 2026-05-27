package com.course.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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

import com.course.request.CheckAnswerRequest;
import com.course.request.QuizRequest;
import com.course.response.QuizResponse;
import com.course.service.iface.IQuizService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    @Autowired
    private IQuizService quizService;

    
    @PostMapping
    public ResponseEntity<?> createQuiz(@RequestBody @Valid QuizRequest request) {
        try {
            QuizResponse createdQuiz = quizService.create(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdQuiz);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi khi import Quiz: " + e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getAllQuizzes(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "courseId", required = false) Integer courseId,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            Pageable pageable) {
        return ResponseEntity.ok(quizService.findAll(pageable, title, courseId, accountId)); 
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getQuizById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(quizService.findById(id));
    }
    

    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuiz(@PathVariable("id") Integer id, @RequestBody @Valid QuizRequest req) {
        return ResponseEntity.ok(quizService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuiz(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(quizService.delete(id));
    }

    //get quizzes for client
    @GetMapping("/client")
    public ResponseEntity<?> getQuizzesForClient(
            @RequestParam(name = "courseId", required = true) Integer courseId) {
        return ResponseEntity.ok(quizService.findByCourseId(courseId)); 
    }

    @PostMapping("client/check-answer")
    public ResponseEntity<?> checkAnswer(@RequestBody @Valid List<CheckAnswerRequest> requests) {
        return ResponseEntity.ok(quizService.checkAnswer(requests));
    }


    //chi gianh cho giang vien
    @GetMapping("/instructor")
    public ResponseEntity<?> getQuizzesForInstructor(
            @RequestParam(name = "courseId", required = false) Integer courseId,
            Pageable pageable) {
        return ResponseEntity.ok(quizService.findByCourseIdForTeacher(courseId)); 
    }


}