package com.course.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.LessonMapper;
import com.course.model.Chapter;
import com.course.model.Lesson;
import com.course.payload.PaginationResponse;
import com.course.repository.ChapterRepository;
import com.course.repository.LessonRepository;
import com.course.request.LessonRequest;
import com.course.response.LessonResponse;
import com.course.service.TempVideoService;
import com.course.service.filter.FLessonService;
import com.course.service.iface.ILessonService;
import com.course.util.S3Util;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LessonService implements ILessonService {

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LessonMapper lessonMapper;

    @Autowired
    private TempVideoService tempVideoService;

    @Autowired
    private S3Util s3Util;

    @Override
    public LessonResponse create(LessonRequest request) {
        Lesson lesson = lessonMapper.toEntity(request);

        // Gán chapter (nếu có)
        if (request.getChapterId() != null) {
            Chapter chapter = chapterRepository.findById(request.getChapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
            lesson.setChapter(chapter);
        }

        String officialKey = tempVideoService.convertTempKeyToOfficial(request.getVideoKey());
        lesson.setVideoKey(officialKey);
        lessonRepository.save(lesson);

        // Dọn video tạm
        tempVideoService.confirmVideo(request.getFormId(), request.getVideoKey());
        return lessonMapper.toResponse(lesson);
    }

    @Override
    public LessonResponse update(Integer id, LessonRequest request) {

        Lesson existing = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        String oldVideoKey = existing.getVideoKey();
        String newVideoKey = request.getVideoKey();

        // 🟢 XỬ LÝ VIDEO NẾU THAY ĐỔI
        if (newVideoKey != null && !newVideoKey.isBlank() && !newVideoKey.equals(oldVideoKey)) {
            try {
                String finalKey = newVideoKey;

                // Nếu là temp → copy sang official
                if (newVideoKey.startsWith("videos/temp/")) {
                    finalKey = tempVideoService.convertTempKeyToOfficial(newVideoKey);
                    log.info("📤 Đã chuyển video temp sang official: {}", finalKey);

                    // Xóa file temp + remove formId khỏi map
                    tempVideoService.confirmVideo(request.getFormId(), newVideoKey);
                }

                // Lưu videoKey mới
                	existing.setVideoKey(finalKey);

                // 🗑️ Xóa video cũ NẾU khác và tồn tại
                if (oldVideoKey != null && !oldVideoKey.isEmpty()
                        && !oldVideoKey.equals(finalKey)) {
                    s3Util.deleteFile(oldVideoKey);
                    log.info("🗑️ Đã xóa video cũ trên S3: {}", oldVideoKey);
                }

            } catch (Exception e) {
                log.error("⚠️ Lỗi xử lý video khi cập nhật bài học: {}", e.getMessage());
            }
        }

        // 🟡 CẬP NHẬT CÁC TRƯỜNG KHÁC
        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        existing.setLessonOrder(request.getLessonOrder());
        existing.setActive(request.getActive());
        existing.setDuration(request.getDuration());

        // Gán chapter nếu có
        if (request.getChapterId() != null) {
            Chapter chapter = chapterRepository.findById(request.getChapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
            existing.setChapter(chapter);
        }

        lessonRepository.save(existing);
        return lessonMapper.toResponse(existing);
    }


    @Override
    public LessonResponse delete(Integer id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        try {
            if (lesson.getVideoKey() != null && !lesson.getVideoKey().isEmpty()) {
                s3Util.deleteFile(lesson.getVideoKey());
                log.info("🗑️ Đã xóa video trên S3: {}", lesson.getVideoKey());
            }
        } catch (Exception e) {
            log.warn("⚠️ Lỗi khi xóa video trên S3: {}", e.getMessage());
        }

        lessonRepository.deleteById(id);
        return lessonMapper.toResponse(lesson);
    }

    @Override
    public LessonResponse findById(Integer id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));
        return lessonMapper.toResponse(lesson);
    }

    @Override
    public PaginationResponse<LessonResponse> findAll(Pageable pageable,
                                                      String title,
                                                      String description,
                                                      List<Integer> chapterId,
                                                      Boolean active,
                                                      Integer lessonOrder,
                                                      Integer accountId) {
        Specification<Lesson> spec = FLessonService.filterSpec(title,
                                                               description,
                                                               chapterId,
                                                               active,
                                                               lessonOrder,
                                                               accountId);
        Page<Lesson> pageResult = lessonRepository.findAll(spec, pageable);

        return PaginationResponse.<LessonResponse>builder()
                .data(lessonMapper.toResponseList(pageResult.getContent()))
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
    
    public void updateVideoKey(Integer lessonId, String videoKey) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id " + lessonId));
        lesson.setVideoKey(videoKey);
        lessonRepository.save(lesson);
    }
}
