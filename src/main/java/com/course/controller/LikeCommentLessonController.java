package com.course.controller;

import java.util.List;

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

import com.course.request.LikeCommentLessonRequest;
import com.course.service.iface.ILikeCommentLessonService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/like-comment-lessons")
public class LikeCommentLessonController {
    @Autowired
    private ILikeCommentLessonService likeCommentLessonService;
    
    @GetMapping
    public ResponseEntity<?> getAllLikeCommentLessons(
            @RequestParam(name = "accountId", required = false) Integer accountId,
            @RequestParam(name = "commentLessonId", required = false) List<Integer> commentLessonId,
            Pageable pageable) {
        return ResponseEntity.ok(likeCommentLessonService.findAll(pageable, accountId, commentLessonId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLikeCommentLessonById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(likeCommentLessonService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<?> createLikeCommentLesson(@RequestBody @Valid LikeCommentLessonRequest req) {
        return ResponseEntity.ok(likeCommentLessonService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLikeCommentLesson(@PathVariable("id") Integer id, @RequestBody @Valid LikeCommentLessonRequest req) {
        return ResponseEntity.ok(likeCommentLessonService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLikeCommentLesson(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(likeCommentLessonService.delete(id));
    }
}
