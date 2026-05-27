package com.course.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.QuizDetailAccountMapper;
import com.course.model.QuizAccount;
import com.course.model.QuizDetailAccount;
import com.course.payload.PaginationResponse;
import com.course.repository.QuizAccountRepository;
import com.course.repository.QuizDetailAccountRepository;
import com.course.request.QuizDetailAccountRequest;
import com.course.response.QuizDetailAccountResponse;
import com.course.service.filter.FQuizDetailAccountService;
import com.course.service.iface.IQuizDetailAccountService;

@Service
public class QuizDetailAccountService implements IQuizDetailAccountService {

    @Autowired
    private QuizDetailAccountRepository quizDetailAccountRepository;

    @Autowired
    private QuizDetailAccountMapper quizDetailAccountMapper;

    @Autowired
    @Lazy
    private QuizAccountRepository quizAccountRepository;

    @Autowired
    @Lazy
    private QuizAccountService quizAccountService;

    @Override
    public QuizDetailAccountResponse findById(Integer id) {
        QuizDetailAccount quizDetailAccount = quizDetailAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy QuizDetailAccount với id: " + id));
        return quizDetailAccountMapper.toResponse(quizDetailAccount);
    }

    @Override
    public QuizDetailAccountResponse create(QuizDetailAccountRequest req) {
        QuizDetailAccount quizDetailAccountModel = quizDetailAccountMapper.toEntity(req);
        quizDetailAccountModel = quizDetailAccountRepository.save(quizDetailAccountModel);
        return quizDetailAccountMapper.toResponse(quizDetailAccountModel);
    }

    @Override
    public QuizDetailAccountResponse update(Integer id, QuizDetailAccountRequest req) {
        findById(id);
        QuizDetailAccount quizDetailAccountModel = quizDetailAccountMapper.toEntity(req);
        quizDetailAccountModel.setId(id);
        quizDetailAccountModel = quizDetailAccountRepository.save(quizDetailAccountModel);
        return quizDetailAccountMapper.toResponse(quizDetailAccountModel);
    }

    @Override
    public QuizDetailAccountResponse delete(Integer id) {
        QuizDetailAccountResponse quizDetailAccountResponse = findById(id);
        quizDetailAccountRepository.deleteById(id);
        return quizDetailAccountResponse;
    }

    @Override
    public PaginationResponse<QuizDetailAccountResponse> findAll(Pageable pageable, String answers, Boolean result,
            Integer questionId, Integer quizAccountId, Integer accountId) {
        
        Specification<QuizDetailAccount> spec = FQuizDetailAccountService.filterSpec(answers, result, questionId, quizAccountId, accountId);

        Page<QuizDetailAccount> pageResult = quizDetailAccountRepository.findAll(spec, pageable);

        List<QuizDetailAccountResponse> dtos = quizDetailAccountMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<QuizDetailAccountResponse>builder()
            .data(dtos)
            .currentPage(pageResult.getNumber())
            .totalItems(pageResult.getTotalElements())
            .totalPages(pageResult.getTotalPages())
            .build();
    }

    @Override
    public List<QuizDetailAccountResponse> createAll(List<QuizDetailAccountRequest> reqs) {

        QuizAccount quizAccount = quizAccountRepository.findById(reqs.get(0).getQuizAccountId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy QuizAccount"));

            
        List<QuizDetailAccount> entities = quizDetailAccountMapper.toEntityList(reqs);
        List<QuizDetailAccount> savedEntities = quizDetailAccountRepository.saveAll(entities);

        int totalCorrect = quizDetailAccountRepository.countByQuizAccountIdAndResultIsTrue(quizAccount.getId());
        int totalQuestions = quizDetailAccountRepository.countByQuizAccountId(quizAccount.getId());
        
        //Cập nhật vào bảng QuizAccount
		quizAccountService.updateQuizAccount(
				quizAccount.getId(), totalCorrect, totalQuestions - totalCorrect);


        return quizDetailAccountMapper.toResponseList(savedEntities);
    } 
    
}
