package com.course.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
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

import com.course.payload.PaginationResponse;
import com.course.request.ChapterFirstRequest;
import com.course.request.ChapterRequest;
import com.course.response.ChapterResponse;
import com.course.service.iface.IChapterService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chapters")
public class ChapterController {

    @Autowired
    private IChapterService iChapterService;

    @GetMapping
    public ResponseEntity<PaginationResponse<ChapterResponse>> getChapters(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "chapterOrder", required = false) Integer chapterOrder,
            @RequestParam(name = "courseId", required = false) Integer courseId,
            @RequestParam(name = "createdFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            @RequestParam(name = "active", required = false) Boolean active,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(iChapterService.findAll(
                pageable, title, chapterOrder, courseId, createdFrom, createdTo, active, accountId
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChapterResponse> getChapter(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iChapterService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ChapterResponse> createChapter(@Valid @RequestBody ChapterRequest request) {
        return ResponseEntity.ok(iChapterService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChapterResponse> updateChapter(
            @PathVariable("id") Integer id,
            @Valid @RequestBody ChapterRequest request
    ) {
        return ResponseEntity.ok(iChapterService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ChapterResponse> deleteChapter(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iChapterService.delete(id));
    }
    
    @PostMapping("/first")
    public ResponseEntity<ChapterResponse> createFirstCourse(@Valid @RequestBody ChapterFirstRequest request) {
        return ResponseEntity.ok(iChapterService.createFirstChapter(request));
    }
    
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<ChapterResponse>> getChaptersByCourse(@PathVariable Integer courseId) {
        return ResponseEntity.ok(iChapterService.getChaptersByCourse(courseId));
    }

    @PutMapping("/course/{courseId}")
    public ResponseEntity<List<ChapterResponse>> updateChaptersBulk(
            @PathVariable Integer courseId,
            @RequestBody List<ChapterRequest> requests) {
        return ResponseEntity.ok(iChapterService.updateChaptersBulk(courseId, requests));
    }

}
