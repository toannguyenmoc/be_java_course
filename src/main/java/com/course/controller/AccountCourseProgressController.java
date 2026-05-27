package com.course.controller;

import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.payload.PaginationResponse;
import com.course.response.AccountCourseProgressResponse;
import com.course.service.iface.IAccountCourseProgressService;

@RestController
@RequestMapping("/api/account-course-progress")
public class AccountCourseProgressController {


    @Autowired
    private IAccountCourseProgressService iAccountCourseProgressService;
    
    @GetMapping
    public ResponseEntity<PaginationResponse<AccountCourseProgressResponse>> getAllAccountCourseProgress(
            @RequestParam(name = "id", required = false) Integer id,
            @RequestParam(name = "totalVideoCourse", required = false) Integer totalVideoCourse,
            @RequestParam(name = "totalVideoCompleted", required = false) Integer totalVideoCompleted,
            @RequestParam(name = "courseRegistrationId", required = false) Integer courseRegistrationId,
            @RequestParam(name = "updatedAt", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date updatedAt,
            Pageable pageable) {
        return ResponseEntity.ok(iAccountCourseProgressService.findAll(pageable, id,
            totalVideoCourse, totalVideoCompleted, updatedAt, courseRegistrationId)); 
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAccountCourseProgressById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iAccountCourseProgressService.findById(id));
    }
    
    // @PostMapping
    // public ResponseEntity<?> createAccountCourseProgress(@RequestBody @Valid AnswerRequest req) {
    //     return ResponseEntity.ok(answerService.create(req));
    // }

    // @PutMapping("/{id}")
    // public ResponseEntity<?> updateAnswer(@PathVariable("id") Integer id, @RequestBody @Valid AnswerRequest req) {
    //     return ResponseEntity.ok(answerService.update(id, req));
    // }

    // @DeleteMapping("/{id}")
    // public ResponseEntity<?> deleteAnswer(@PathVariable("id") Integer id) {
    //     return ResponseEntity.ok(answerService.delete(id));
    // }
}
