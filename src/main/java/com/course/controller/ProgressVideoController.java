package com.course.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.request.ProgressVideoRequest;
import com.course.response.ProgressVideoResponse;
import com.course.payload.PaginationResponse;
import com.course.service.iface.IProgressVideoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/progress-videos")
public class ProgressVideoController {

    @Autowired
    private IProgressVideoService iProgressVideoService;

    // Lấy danh sách progressVideos có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<ProgressVideoResponse>> getFilteredProgressVideos(
            @RequestParam(name = "accountId", required = false) Integer accountId,
            @RequestParam(name = "lessonVideoId", required = false) List<Integer> lessonVideoIds,
            @RequestParam(name = "startedAt", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startedAt,
            @RequestParam(name = "completedAt", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date completedAt,
            @RequestParam(name = "status", required = false) Boolean status,
            @RequestParam(name = "minWatchedDuration", required = false) Integer minWatchedDuration,
            @RequestParam(name = "maxWatchedDuration", required = false) Integer maxWatchedDuration,
            Pageable pageable
    ) {
        return ResponseEntity.ok(iProgressVideoService.findAll(
                pageable, accountId, lessonVideoIds,
                startedAt, completedAt, status,
                minWatchedDuration, maxWatchedDuration
        ));
    }

    // Lấy chi tiết 1 progressVideo
    @GetMapping("/{id}")
    public ResponseEntity<ProgressVideoResponse> getProgressVideoById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iProgressVideoService.findById(id));
    }

    // Tạo mới progressVideo
    @PostMapping
    public ResponseEntity<ProgressVideoResponse> createProgressVideo(@Valid @RequestBody ProgressVideoRequest request) {
        return ResponseEntity.ok(iProgressVideoService.create(request));
    }

    // Cập nhật progressVideo
    @PutMapping("/{id}")
    public ResponseEntity<ProgressVideoResponse> updateProgressVideo(
            @PathVariable("id") Integer id,
            @Valid @RequestBody ProgressVideoRequest request
    ) {
        return ResponseEntity.ok(iProgressVideoService.update(id, request));
    }

    // Xóa progressVideo
    @DeleteMapping("/{id}")
    public ResponseEntity<ProgressVideoResponse> deleteProgressVideo(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iProgressVideoService.delete(id));
    }
}
