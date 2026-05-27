package com.course.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.model.Lesson;
import com.course.model.TempVideo;
import com.course.payload.PaginationResponse;
import com.course.repository.LessonRepository;
import com.course.request.LessonRequest;
import com.course.response.LessonResponse;
import com.course.service.TempVideoService;
import com.course.service.iface.ILessonService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

	@Autowired
	private ILessonService iLessonService;

	@Autowired
	private TempVideoService tempVideoService;

	@Autowired
	private LessonRepository lessonRepository;

	@GetMapping
	public ResponseEntity<PaginationResponse<LessonResponse>> getVideos(
			@RequestParam(name = "chapterId", required = false) List<Integer> chapterIds,
			@RequestParam(name = "title", required = false) String title,
			@RequestParam(name = "description", required = false) String description,
			@RequestParam(name = "lessonOrder", required = false) Integer lessonOrder,
			@RequestParam(name = "accountId", required = false) Integer accountId,
			@RequestParam(name = "active", required = false) Boolean active, Pageable pageable) {
		return ResponseEntity.ok(iLessonService.findAll(pageable, title, description, chapterIds, active, lessonOrder, accountId));
	}

	@GetMapping("/{id}")
	public ResponseEntity<LessonResponse> getLesson(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(iLessonService.findById(id));
	}

	@PostMapping
	public ResponseEntity<LessonResponse> createLesson(@RequestBody LessonRequest request) {
		return ResponseEntity.ok(iLessonService.create(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<LessonResponse> updateLesson(@PathVariable("id") Integer id,
			@Valid @RequestBody LessonRequest request) {
		return ResponseEntity.ok(iLessonService.update(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<LessonResponse> deleteLesson(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(iLessonService.delete(id));
	}

	// ✅ Confirm video tạm -> chuyển sang thư mục chính thức
	@PostMapping("/confirm-video")
	public ResponseEntity<String> confirmVideo(@RequestParam String formId, @RequestParam String confirmedKey) {
	    // 1. Lấy temp video
	    TempVideo temp = tempVideoService.getTempVideo(formId)
	            .orElseThrow(() -> new RuntimeException("Temp video không tồn tại"));

	    // 2. Copy sang official nếu là temp
	    String officialKey = tempVideoService.convertTempKeyToOfficial(confirmedKey);

	    // 3. Gắn vào lesson (cần lessonId liên kết với formId)
	    Integer lessonId = temp.getLessonId(); // hoặc bạn cần thêm trường lessonId vào TempVideo
	    if (lessonId != null) {
	        Lesson lesson = lessonRepository.findById(lessonId)
	                .orElseThrow(() -> new RuntimeException("Lesson not found"));
	        lesson.setVideoKey(officialKey); // ⭐ cập nhật videoKey
	        lessonRepository.save(lesson);
	    }

	    // 4. Xóa temp khỏi map
	    tempVideoService.cancelVideo(formId);

	    return ResponseEntity.ok("✅ Video đã xác nhận và gắn vào lesson");
	}


}
