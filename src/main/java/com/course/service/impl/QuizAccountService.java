package com.course.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.QuizAccountMapper;
import com.course.model.QuizAccount;
import com.course.model.QuizDetailAccount;
import com.course.payload.PaginationResponse;
import com.course.repository.QuizAccountRepository;
import com.course.request.QuizAccountRequest;
import com.course.response.QuizAccountResponse;
import com.course.service.filter.FQuizAccountService;
import com.course.service.iface.IQuizAccountService;

@Service
public class QuizAccountService implements IQuizAccountService {

    @Autowired
    private QuizAccountRepository quizAccountRepository;

    @Autowired
    private QuizAccountMapper quizAccountMapper;

    @Override
    public QuizAccountResponse findById(Integer id) {
        QuizAccount quizAccountModel = quizAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy QuizAccount với id: " + id));
        return quizAccountMapper.toResponse(quizAccountModel);
    }

    @Override
    public QuizAccountResponse create(QuizAccountRequest req) {
        QuizAccount quizAccountModel = quizAccountMapper.toEntity(req);
        quizAccountModel = quizAccountRepository.save(quizAccountModel);
        return quizAccountMapper.toResponse(quizAccountModel);
    }

    @Override
    public QuizAccountResponse update(Integer id, QuizAccountRequest req) {
        findById(id);
        QuizAccount quizAccountModel = quizAccountMapper.toEntity(req);
        quizAccountModel.setId(id);
        quizAccountModel = quizAccountRepository.save(quizAccountModel);
        return quizAccountMapper.toResponse(quizAccountModel);
    }

    @Override
    public QuizAccountResponse delete(Integer id) {
        QuizAccountResponse quizAccountResponse = findById(id);
        quizAccountRepository.deleteById(id);
        return quizAccountResponse;
    }

    @Override
    public PaginationResponse<QuizAccountResponse> findAll(Pageable pageable, Integer totalCorrect, Integer totalWrong,
            Boolean completed, Integer quizId, Integer teacherAccountId,
            Integer studentAccountId) {

        Specification<QuizAccount> spec = FQuizAccountService.filterSpec(totalCorrect, totalWrong, completed, quizId,
                teacherAccountId, studentAccountId);

        Page<QuizAccount> pageResult = quizAccountRepository.findAll(spec, pageable);

        List<QuizAccountResponse> dtos = quizAccountMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<QuizAccountResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    // update lai so correct va so wrong sau khi lam xong quiz
    public QuizAccountResponse updateQuizAccount(Integer quizAccountId, int totalCorrect, int totalWrong) {

        QuizAccount quizAccount = quizAccountRepository.findById(quizAccountId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Không tìm thấy QuizAccount với id: " + quizAccountId));

        quizAccount.setTotalCorrect(totalCorrect);
        quizAccount.setTotalWrong(totalWrong);
        // đã trả lời hết số câu hỏi thì completed = true
  //    Chỉ đánh dấu completed nếu quiz chưa hoàn thành
        if (!quizAccount.isCompleted()) {
            // Chỉ completed khi không có câu trả lời sai
            quizAccount.setCompleted(totalWrong == 0);
        }

        quizAccount = quizAccountRepository.save(quizAccount);

        return quizAccountMapper.toResponse(quizAccount);
    }
}
