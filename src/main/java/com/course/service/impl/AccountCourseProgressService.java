package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.AccountCourseProgressMapper;
import com.course.model.AccountCourseProgress;
import com.course.model.CourseRegistration;
import com.course.model.Lesson;
import com.course.payload.PaginationResponse;
import com.course.repository.AccountCourseProgressRepository;
import com.course.repository.CourseRegistrationRepository;
import com.course.repository.LessonRepository;
import com.course.response.AccountCourseProgressResponse;
import com.course.service.filter.FAccountCourseProgessService;
import com.course.service.iface.IAccountCourseProgressService;
import com.course.service.iface.ICourseRegistrationService;

@Service
public class AccountCourseProgressService implements IAccountCourseProgressService {

    @Autowired
    private AccountCourseProgressRepository accountCourseProgressRepository;

    @Autowired
    private AccountCourseProgressMapper accountCourseProgressMapper;

    @Autowired
    private ICourseRegistrationService iCourseRegistrationService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CourseRegistrationRepository courseRegistrationRepository;

    @Override
    public AccountCourseProgressResponse create(Integer courseRegistrationId, Integer totalVideoCourse) {
        AccountCourseProgress accountCourseProgressModel = new AccountCourseProgress();
        // kiem tra ton tai
        iCourseRegistrationService.findById(courseRegistrationId);
        CourseRegistration courseRegistration = new CourseRegistration();
        courseRegistration.setId(courseRegistrationId);
        accountCourseProgressModel.setCourseRegistration(courseRegistration);
        accountCourseProgressModel.setTotalVideoCourse(totalVideoCourse);

        return accountCourseProgressMapper.toResponse(accountCourseProgressRepository.save(accountCourseProgressModel));
    }

    @Override
    public AccountCourseProgressResponse delete(Integer id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public AccountCourseProgressResponse findById(Integer id) {
        AccountCourseProgress accountCourseProgressModel = accountCourseProgressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("not found accountCourseProgress id: " + id));
        return accountCourseProgressMapper.toResponse(accountCourseProgressModel);
    }

    @Override
    public PaginationResponse<AccountCourseProgressResponse> findAll(Pageable pageable, Integer id,
            Integer totalVideoCourse, Integer totalVideoCompleted, Date updatedAt, Integer courseRegistrationId) {

        Specification<AccountCourseProgress> spec = FAccountCourseProgessService.filterSpec(id, totalVideoCourse,
                totalVideoCompleted, updatedAt, courseRegistrationId);

        Page<AccountCourseProgress> pageResult = accountCourseProgressRepository.findAll(spec, pageable);

        List<AccountCourseProgressResponse> dtos = accountCourseProgressMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<AccountCourseProgressResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    @Override
    public AccountCourseProgressResponse update(Integer accountId, Integer lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("not found lesson id: " + lessonId));
        Integer courseId = lesson.getChapter().getCourse().getId();

        CourseRegistration courseRegistration = courseRegistrationRepository.findByCourseIdAndAccountId(courseId,
                accountId);

        AccountCourseProgress accountCourseProgress = accountCourseProgressRepository
                .findByCourseRegistrationId(courseRegistration.getId());
        if (accountCourseProgress.getTotalVideoCompleted() < accountCourseProgress.getTotalVideoCourse()) {
            accountCourseProgress.setTotalVideoCompleted(
                    accountCourseProgress.getTotalVideoCompleted() + 1);
        }

        return accountCourseProgressMapper.toResponse(accountCourseProgressRepository.save(accountCourseProgress));
    }

}
