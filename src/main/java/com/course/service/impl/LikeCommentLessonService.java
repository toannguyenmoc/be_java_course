package com.course.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.LikeCommentLessonMapper;
import com.course.model.LikeCommentLesson;
import com.course.payload.PaginationResponse;
import com.course.repository.LikeCommentLessonRepository;
import com.course.request.LikeCommentLessonRequest;
import com.course.response.LikeCommentLessonResponse;
import com.course.service.filter.FLikeCommentLesson;
import com.course.service.iface.ILikeCommentLessonService;

@Service
public class LikeCommentLessonService implements ILikeCommentLessonService {

    @Autowired
    private LikeCommentLessonRepository likeCommentLessonRepository;

    @Autowired
    private LikeCommentLessonMapper likeCommentLessonMapper;

    @Override
    public LikeCommentLessonResponse create(LikeCommentLessonRequest request) {
        LikeCommentLesson likeCommentLesson = likeCommentLessonMapper.toEntity(request);
        likeCommentLessonRepository.save(likeCommentLesson);
        return likeCommentLessonMapper.toResponse(likeCommentLesson);
    }

    @Override
    public LikeCommentLessonResponse update(Integer id, LikeCommentLessonRequest request) {
        LikeCommentLesson likeCommentLesson = likeCommentLessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LikeCommentLesson not found with id: " + id));
        likeCommentLesson.setStatus(request.isStatus());
        likeCommentLessonRepository.save(likeCommentLesson);
        return likeCommentLessonMapper.toResponse(likeCommentLesson);
    }

    @Override
    public LikeCommentLessonResponse delete(Integer id) {
        LikeCommentLesson likeCommentLesson = likeCommentLessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LikeCommentLesson not found with id: " + id));
        likeCommentLessonRepository.delete(likeCommentLesson);
        return likeCommentLessonMapper.toResponse(likeCommentLesson);
    }

    @Override
    public LikeCommentLessonResponse findById(Integer id) {
        LikeCommentLesson likeCommentLesson = likeCommentLessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LikeCommentLesson not found with id: " + id));

        return likeCommentLessonMapper.toResponse(likeCommentLesson);
    }

    @Override
    public PaginationResponse<LikeCommentLessonResponse> findAll(Pageable pageable, Integer accountId,
        List<Integer> commentLessonId) {
        Specification<LikeCommentLesson> spec = FLikeCommentLesson.filterSpec(accountId, commentLessonId);

		Page<LikeCommentLesson> pageResult = likeCommentLessonRepository.findAll(spec, pageable);

		List<LikeCommentLessonResponse> dtos = likeCommentLessonMapper.toResponseList(pageResult.getContent());

		return PaginationResponse.<LikeCommentLessonResponse>builder().data(dtos).currentPage(pageResult.getNumber())
				.totalItems(pageResult.getTotalElements()).totalPages(pageResult.getTotalPages()).build();
    }
    
}
