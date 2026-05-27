package com.course.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.AnswerMapper;
import com.course.model.Answer;
import com.course.payload.PaginationResponse;
import com.course.repository.AnswerRepository;
import com.course.request.AnswerRequest;
import com.course.response.AnswerResponse;
import com.course.service.filter.FAnswerService;
import com.course.service.iface.IAnswerService;

@Service
public class AnswerService implements IAnswerService{

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private AnswerMapper answerMapper;

    @Override
    public AnswerResponse findById(Integer id) {
        Answer answerModel = answerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Answer với id: " + id));
        return answerMapper.toResponse(answerModel);
    }

    @Override
    public AnswerResponse create(AnswerRequest req) {
        Answer answerModel = answerMapper.toEntity(req);
        answerModel = answerRepository.save(answerModel);
        return answerMapper.toResponse(answerModel);

    }

    @Override
    public AnswerResponse update(Integer id, AnswerRequest req) {
        findById(id);
        Answer answerModel = answerMapper.toEntity(req);
        answerModel.setId(id);
        answerModel = answerRepository.save(answerModel);
        return answerMapper.toResponse(answerModel);
    }

    @Override
    public AnswerResponse delete(Integer id) {
        AnswerResponse answerResponse = findById(id);
        answerRepository.deleteById(id);
        return answerResponse;
    }

    @Override
    public PaginationResponse<AnswerResponse> findAll(Pageable pageable, String title, Boolean correct,
            Integer questionId, Integer accountId) {
        Specification<Answer> spec = FAnswerService.filterSpec(title, correct, questionId, accountId);

        Page<Answer> pageResult = answerRepository.findAll(spec, pageable);

        List<AnswerResponse> dtos = answerMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<AnswerResponse>builder()
            .data(dtos)
            .currentPage(pageResult.getNumber())
            .totalItems(pageResult.getTotalElements())
            .totalPages(pageResult.getTotalPages())
            .build();
    }

    @Override
    public List<AnswerResponse> findByQuestionId(Integer questionId) {
        
        return answerMapper.toResponseList(answerRepository.findByQuestionId(questionId));
    }
    
}
