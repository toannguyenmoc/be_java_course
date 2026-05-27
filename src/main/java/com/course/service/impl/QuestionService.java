package com.course.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.QuestionMapper;
import com.course.model.Question;
import com.course.payload.PaginationResponse;
import com.course.repository.QuestionRepository;
import com.course.request.QuestionRequest;
import com.course.response.QuestionResponse;
import com.course.service.filter.FQuestionService;
import com.course.service.iface.IAnswerService;
import com.course.service.iface.IQuestionService;

@Service
public class QuestionService implements IQuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    @Lazy
    private IAnswerService iAnswerService;

    @Override
    public QuestionResponse findById(Integer id) {
        Question question = questionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy question với id: "+id));
        return questionMapper.toResponse(question, iAnswerService);
    }

    @Override
    public QuestionResponse create(QuestionRequest req) {
        Question question = questionMapper.toEntity(req);
        return questionMapper.toResponse(questionRepository.save(question), iAnswerService);
    }

    @Override
    public QuestionResponse update(Integer id, QuestionRequest req) {
        findById(id);
        Question question = questionMapper.toEntity(req);
        question.setId(id);
        return questionMapper.toResponse(questionRepository.save(question), iAnswerService);
    }

    @Override
    public QuestionResponse delete(Integer id) {
        QuestionResponse questionResponse = findById(id);
        questionRepository.deleteById(id);
        return questionResponse;
    }

    @Override
    public PaginationResponse<QuestionResponse> findAll(Pageable pageable, String keyword, String title, String content,
            Boolean status, Integer quizId, Integer accountId) {
        
        Specification<Question> spec = FQuestionService.filterSpec(keyword, title, content, status, quizId, accountId);

        Page<Question> pageResult = questionRepository.findAll(spec, pageable);

        List<QuestionResponse> dtos = questionMapper.toResponseList(pageResult.getContent(), iAnswerService);
        
        return PaginationResponse.<QuestionResponse>builder()
            .data(dtos)
            .currentPage(pageResult.getNumber())
            .totalItems(pageResult.getTotalElements())
            .totalPages(pageResult.getTotalPages())
            .build();
    }

    @Override
    public List<QuestionResponse> findByQuizId(Integer quizId) {
        List<Question> questions = questionRepository.findByQuizId(quizId);
        return questionMapper.toResponseList(questions, iAnswerService);
    }
    
}
