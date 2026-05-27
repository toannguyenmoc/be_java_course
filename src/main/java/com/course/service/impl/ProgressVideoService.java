package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.ProgressVideoMapper;
import com.course.model.ProgressVideo;
import com.course.payload.PaginationResponse;
import com.course.repository.ProgressVideoRepository;
import com.course.request.ProgressVideoRequest;
import com.course.response.LessonResponse;
import com.course.response.ProgressVideoResponse;
import com.course.service.filter.FProgressVideoService;
import com.course.service.iface.IAccountCourseProgressService;
import com.course.service.iface.ILessonService;
import com.course.service.iface.IProgressVideoService;

@Service
public class ProgressVideoService implements IProgressVideoService {

    @Autowired
    private ProgressVideoRepository progressVideoRepository;

    @Autowired
    private ProgressVideoMapper progressVideoMapper;

    @Autowired
    private ILessonService iLessonService;

    @Autowired
    @Lazy
    private IAccountCourseProgressService iAccountCourseProgressService;

    @Override
    public ProgressVideoResponse create(ProgressVideoRequest request) {
        ProgressVideo entity = progressVideoMapper.toEntity(request);
        entity.setStatus(false);
        return progressVideoMapper.toResponse(progressVideoRepository.save(entity));
    }

    @Override
    public ProgressVideoResponse delete(Integer id) {
        ProgressVideoResponse dto = findById(id);
        progressVideoRepository.deleteById(id);
        return dto;
    }

    @Override
    public PaginationResponse<ProgressVideoResponse> findAll(
            Pageable pageable,
            Integer accountId,
            List<Integer> lessonVideoId,
            Date startedAt,
            Date completedAt,
            Boolean status,
            Integer minWatchedDuration,
            Integer maxWatchedDuration) {
        Specification<ProgressVideo> spec = FProgressVideoService.filterSpec(
                accountId,
                lessonVideoId,
                startedAt,
                completedAt,
                status,
                minWatchedDuration,
                maxWatchedDuration);

        Page<ProgressVideo> pageResult = progressVideoRepository.findAll(spec, pageable);
        List<ProgressVideoResponse> dtos = progressVideoMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<ProgressVideoResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    @Override
    public ProgressVideoResponse findById(Integer id) {
        ProgressVideo entity = progressVideoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProgressVideo not found"));
        return progressVideoMapper.toResponse(entity);
    }

    @Override
    public ProgressVideoResponse update(Integer id, ProgressVideoRequest request) {

        // Lấy entity thật từ DB
        ProgressVideo entity = progressVideoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProgressVideo not found"));

        // Lấy thời lượng video
        LessonResponse lessonResponse = iLessonService.findById(request.getLessonId());
        int duration = lessonResponse.getDuration();

        int newWatch = request.getWatchedDuration();

        // Không cho vượt quá duration
        if (newWatch > duration) {
            newWatch = duration;
        }

        // Không cho giảm (chống tua lùi)
        if (newWatch < entity.getWatchedDuration()) {
            newWatch = entity.getWatchedDuration();
        }

        // Không cho tăng quá nhanh
        int MAX_STEP = 15;
        if (newWatch - entity.getWatchedDuration() > MAX_STEP) {
            newWatch = entity.getWatchedDuration() + MAX_STEP;
        }

        // Update watchedDuration
        entity.setWatchedDuration(newWatch);

        // Tính %
        double percent = (double) newWatch / duration * 100;

        // Chỉ set completed 1 lần duy nhất
        if (percent >= 80 && !entity.isStatus()) {
            entity.setStatus(true);
            entity.setCompletedAt(new Date());
            // cap nhat so video  completed progress course
            iAccountCourseProgressService.update(request.getAccountId(), request.getLessonId());
        }

        progressVideoRepository.save(entity);

        return progressVideoMapper.toResponse(entity);
    }

}
