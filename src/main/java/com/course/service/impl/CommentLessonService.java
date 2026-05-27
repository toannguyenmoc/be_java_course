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
import com.course.mapper.CommentLessonMapper;
import com.course.model.CommentLesson;
import com.course.payload.PaginationResponse;
import com.course.repository.CommentLessonRepository;
import com.course.request.CommentLessonRequest;
import com.course.response.CommentLessonResponse;
import com.course.service.filter.FCommentLessonService;
import com.course.service.iface.ICommentLessonService;
import com.course.util.S3Util;

@Service
public class CommentLessonService implements ICommentLessonService {

    @Autowired
    private CommentLessonRepository commentLessonRepository;

    @Autowired
    private CommentLessonMapper commentLessonMapper;

    @Autowired
    private S3Util s3Util;

    @Override
    @Transactional
    public CommentLessonResponse create(CommentLessonRequest request) {
        CommentLesson comment = commentLessonMapper.toEntity(request);

        // gắn parent nếu có parentId
        if (request.getParentId() != null) {
            CommentLesson parent = commentLessonRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent comment not found"));
            comment.setParent(parent);
        }else{
            comment.setParent(null);
        }

        return commentLessonMapper.toResponse(commentLessonRepository.save(comment), s3Util);
    }

    @Override
    public CommentLessonResponse update(Integer id, CommentLessonRequest request) {
        CommentLesson comment = commentLessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        // cập nhật nội dung comment
        comment.setComment(request.getComment());

        // cập nhật parent
        // if (request.getParentId() != null) {
        //     CommentLesson parent = commentLessonRepository.findById(request.getParentId())
        //             .orElseThrow(() -> new ResourceNotFoundException("Parent comment not found"));
        //     comment.setParent(parent);
        // } else {
        //     comment.setParent(null);
        // }

        return commentLessonMapper.toResponse(commentLessonRepository.save(comment), s3Util);
    }

    @Override
    public CommentLessonResponse delete(Integer id) {
        
        CommentLesson comment = commentLessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        comment.setDeleted(true);
        CommentLessonResponse dto = commentLessonMapper.toResponse(commentLessonRepository.save(comment), s3Util);
        return dto;
    }

    @Override
    public CommentLessonResponse findById(Integer id) {
        CommentLesson comment = commentLessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        return commentLessonMapper.toResponse(comment, s3Util);
    }

    @Override
    public PaginationResponse<CommentLessonResponse> findAll(
            Pageable pageable,
            String comment,
            Integer accountId,
            Integer lessonVideoId,
            Integer parentId,
            Date createdFrom,
            Date createdTo
    ) {
        Specification<CommentLesson> spec = FCommentLessonService.filterSpec(
                comment,
                accountId,
                lessonVideoId,
                parentId,
                createdFrom,
                createdTo
        );

        Page<CommentLesson> pageResult = commentLessonRepository.findAll(spec, pageable);
        List<CommentLessonResponse> dtos = commentLessonMapper.toResponseList(pageResult.getContent(), s3Util);

        return PaginationResponse.<CommentLessonResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
}
