package com.course.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.request.CommentLessonRequest;
import com.course.response.CommentLessonResponse;
import com.course.payload.PaginationResponse;
import com.course.service.iface.ICommentLessonService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/comment-lessons")
public class CommentLessonController {

    @Autowired
    private ICommentLessonService iCommentLessonService;

    // Lấy danh sách commentLessons có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<CommentLessonResponse>> getFilteredCommentLessons(
            @RequestParam(name = "comment", required = false) String comment,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            @RequestParam(name = "lessonVideoId", required = false) Integer lessonVideoId,
            @RequestParam(name = "parentId", required = false) Integer parentId,
            @RequestParam(name = "createdFrom", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            Pageable pageable
    ) {
        return ResponseEntity.ok(iCommentLessonService.findAll(
                pageable, comment, accountId, lessonVideoId, parentId, createdFrom, createdTo
        ));
    }

    // Lấy chi tiết 1 commentLesson
    @GetMapping("/{id}")
    public ResponseEntity<CommentLessonResponse> getCommentLessonById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iCommentLessonService.findById(id));
    }

    // Tạo mới commentLesson
    @PostMapping
    public ResponseEntity<CommentLessonResponse> createCommentLesson(
            @Valid @RequestBody CommentLessonRequest request
    ) {
        return ResponseEntity.ok(iCommentLessonService.create(request));
    }

    // Cập nhật commentLesson
    @PutMapping("/{id}")
    public ResponseEntity<CommentLessonResponse> updateCommentLesson(
            @PathVariable("id") Integer id,
            @Valid @RequestBody CommentLessonRequest request
    ) {
        return ResponseEntity.ok(iCommentLessonService.update(id, request));
    }

    // Xóa commentLesson
    @DeleteMapping("/{id}")
    public ResponseEntity<CommentLessonResponse> deleteCommentLesson(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iCommentLessonService.delete(id));
    }
}
