package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.ChapterMapper;
import com.course.mapper.aggregate.ChapterFirstMapper;
import com.course.model.Chapter;
import com.course.model.Lesson;
import com.course.payload.PaginationResponse;
import com.course.repository.ChapterRepository;
import com.course.repository.CourseRepository;
import com.course.repository.LessonRepository;
import com.course.request.ChapterFirstRequest;
import com.course.request.ChapterRequest;
import com.course.response.ChapterResponse;
import com.course.service.TempVideoService;
import com.course.service.filter.FChapterService;
import com.course.service.iface.IChapterService;

@Service
public class ChapterService implements IChapterService {

    @Autowired
    private ChapterRepository chapterRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ChapterMapper chapterMapper;
    
    @Autowired
    private ChapterFirstMapper chapterFirstMapper;
    
    @Autowired
    private TempVideoService tempVideoService;

    @Override
    public ChapterResponse create(ChapterRequest request) {
        Chapter chapter = chapterMapper.toEntity(request);
        return chapterMapper.toResponse(chapterRepository.save(chapter));
    }

    @Override
    public ChapterResponse update(Integer id, ChapterRequest request) {
        findById(id); // đảm bảo tồn tại
        Chapter chapter = chapterMapper.toEntity(request);
        chapter.setId(id);
        return chapterMapper.toResponse(chapterRepository.save(chapter));
    }

    // XÓA MỀM: chỉ đổi trạng thái active = false
    @Override
    @Transactional
    public ChapterResponse delete(Integer id) {
        Chapter chapter = chapterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương cần xoá"));

        // Nếu chapter đã bị xoá mềm trước đó thì không làm gì
        if (!chapter.isActive()) {
            return chapterMapper.toResponse(chapter);
        }

        // Đặt active = false để đánh dấu xoá mềm
        chapter.setActive(false);
        chapter.setChapterOrder(-1);
        chapterRepository.save(chapter);
        
        reorderChapters(chapter.getCourse().getId());
        // Trả về thông tin chương vừa xoá
        return chapterMapper.toResponse(chapter);
    }

    @Override
    public ChapterResponse findById(Integer id) {
        Chapter chapter = chapterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        return chapterMapper.toResponse(chapter);
    }

    @Override
    public PaginationResponse<ChapterResponse> findAll(
            Pageable pageable,
            String title,
            Integer chapterOrder,
            Integer courseId,
            Date createdFrom,
            Date createdTo,
            Boolean active,
            Integer accountId
    ) {
        Specification<Chapter> spec = FChapterService.filterSpec(
                title, courseId, chapterOrder, createdFrom, createdTo, active, accountId
        );

        Page<Chapter> pageResult = chapterRepository.findAll(spec, pageable);
        List<ChapterResponse> dtos = chapterMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<ChapterResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
    
    @Override
    public List<ChapterResponse> findByCourseId(Integer courseId) {
        return chapterMapper.toResponseList(
                chapterRepository.findByCourseId(courseId)
        );
    }
    
    @Override
    @Transactional
    public ChapterResponse createFirstChapter(ChapterFirstRequest request) {
    	// đếm chương
    	int count = chapterRepository.countByCourseIdAndActiveTrue(request.getCourseId());

        // Lưu chương
        Chapter chapter = chapterFirstMapper.toChapter(request);
        chapter.setCourse(courseRepository.getReferenceById(request.getCourseId()));
        chapter.setActive(true);
        chapter.setChapterOrder(count + 1);
        chapter = chapterRepository.save(chapter);

        // Lưu bài học đầu tiên
        Lesson lesson = chapterFirstMapper.toLesson(request);
        lesson.setChapter(chapter);

        // Xử lý video tạm
        if (request.getVideoKey() != null && !request.getVideoKey().isBlank()) {
            try {
                String officialKey = tempVideoService.convertTempKeyToOfficial(request.getVideoKey());
                lesson.setVideoKey(officialKey);
                tempVideoService.confirmVideo(request.getFormId(), request.getVideoKey());
            } catch (Exception e) {
                System.err.println("Lỗi khi xác nhận video tạm: " + e.getMessage());
            }
        }

        lesson = lessonRepository.save(lesson);

        // Gắn bài học vào chương để map sang DTO
        chapter.setLessons(List.of(lesson));

        return chapterMapper.toResponse(chapter);
    }
    
    @Override
    public boolean isChapterOrderExists(Integer courseId, int chapterOrder) {
        return chapterRepository.existsByCourseIdAndChapterOrder(courseId, chapterOrder);
    }
    
    @Override
    public boolean isChapterOrderExistsForUpdate(Integer id, int courseId, int chapterOrder) {
        return chapterRepository.existsByCourseIdAndChapterOrderAndIdNot(courseId, chapterOrder, id);
    }
    
    @Override
    public List<ChapterResponse> getChaptersByCourse(Integer courseId) {
        List<Chapter> chapters = chapterRepository.findByCourseIdAndActiveTrueOrderByChapterOrder(courseId);
        return chapterMapper.toResponseList(chapters);
    }
    
    @Override
    @Transactional
    public List<ChapterResponse> updateChaptersBulk(Integer courseId, List<ChapterRequest> requests) {
        courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khoá học"));

        // Lấy danh sách chương còn active
        List<Chapter> activeChapters = chapterRepository.findByCourseIdAndActiveTrueOrderByChapterOrder(courseId);

        // Cập nhật thứ tự + tiêu đề theo request
        for (ChapterRequest req : requests) {
            Chapter ch = activeChapters.stream()
                    .filter(c -> c.getId().equals(req.getId()))
                    .findFirst()
                    .orElse(null);

            if (ch != null) {
                ch.setTitle(req.getTitle());
                ch.setChapterOrder(req.getChapterOrder());
            }
        }

        chapterRepository.saveAll(activeChapters);
        return chapterMapper.toResponseList(activeChapters);
    }
    
    @Transactional
    public void reorderChapters(Integer courseId) {
        List<Chapter> activeChapters = chapterRepository.findByCourseIdAndActiveTrueOrderByChapterOrder(courseId);

        for (int i = 0; i < activeChapters.size(); i++) {
            activeChapters.get(i).setChapterOrder(i + 1);
        }

        chapterRepository.saveAll(activeChapters);
    }

}
