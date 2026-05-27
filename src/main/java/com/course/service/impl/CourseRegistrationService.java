package com.course.service.impl;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.CourseRegistrationMapper;
import com.course.model.Account;
import com.course.model.Course;
import com.course.model.CourseRegistration;
import com.course.payload.PaginationResponse;
import com.course.repository.CourseRegistrationRepository;
import com.course.request.CourseRegistrationForCourseFreeRequest;
import com.course.response.CommissionResponse;
import com.course.response.CourseRegistrationResponse;
import com.course.response.CourseResponse;
import com.course.service.filter.FCourseRegistrationService;
import com.course.service.iface.IAccountCourseProgressService;
import com.course.service.iface.IAccountService;
import com.course.service.iface.ICommissionService;
import com.course.service.iface.ICourseRegistrationService;
import com.course.service.iface.ICourseService;
import com.course.util.PaymentUtil;

@Service
public class CourseRegistrationService implements ICourseRegistrationService {

    @Autowired
    private CourseRegistrationRepository courseRegistrationRepository;

    @Autowired
    @Lazy
    private CourseRegistrationMapper courseRegistrationMapper;

    @Autowired
    @Lazy
    private ICourseService iCourseService;

    @Autowired
    @Lazy
    private IAccountService iAccountService;

    @Autowired
    @Lazy
    private ICommissionService iCommissionService;

    @Autowired
    @Lazy
    private IAccountCourseProgressService iAccountCourseProgressService;

    @Override
    public CourseRegistrationResponse findById(Integer id) {
        CourseRegistration courseRegistration = courseRegistrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CourseRegistration not found id: " + id));

        return courseRegistrationMapper.toResponse(courseRegistration, iCourseService);
    }

    // Tìm kiếm theo courseId và accountId và chỉ trả về nếu status = 1 (đã hoàn
    // thành)
    @Override
    public CourseRegistrationResponse findByCourseIdAndAccountId(Integer courseId,
            Integer accountId) {
        CourseRegistration courseRegistration = courseRegistrationRepository
                .findByCourseIdAndAccountId(courseId, accountId);
        if (courseRegistration == null || courseRegistration.getStatus() != 1) {
            return null;
        }
        return courseRegistrationMapper.toResponse(courseRegistration, iCourseService);
    }

    @Override
    public PaginationResponse<CourseRegistrationResponse> findAll(Date fromDate,
            Date toDate,
            Integer accountIdMyCourse,
            Integer status,
            //Loc theo course
            String keyword,
            String title,
            String slug,
            Double minPrice,
            Double maxPrice,
            List<Integer> accountIds,
            List<Integer> categoryIds,
            Date createdAt,
            Date updatedAt,
            Pageable pageable) {

        Specification<CourseRegistration> spec = FCourseRegistrationService.filterSpec(
            fromDate, toDate, accountIdMyCourse, status,
            //Loc theo course
            keyword, title, slug, minPrice, maxPrice, accountIds, categoryIds, createdAt, updatedAt);

        Page<CourseRegistration> pageResult = courseRegistrationRepository.findAll(spec,  pageable);
        List<CourseRegistrationResponse> dtos = courseRegistrationMapper.toResponseList(pageResult.getContent(), iCourseService);

        return PaginationResponse.<CourseRegistrationResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    @Override
    public CourseRegistrationResponse create(Integer accountId, Integer courseId, double feePercent, 
        String order, String paymentMethod, double amount, double discount, double commissionPercent, int status) {
       
        //KIEM TRA DA DANG KY CHUA VA PHAI THANH CONG STATUS = 1
        boolean exists = courseRegistrationRepository.existsByAccountIdAndCourseIdAndStatus(accountId, courseId, 1);
        if (exists) {
            return null; // Đã đăng ký rồi
        }

        // kiem tra ton tai
        iCourseService.findById(courseId);
        iAccountService.findById(accountId);
        
        // tao moi entity
        Account account = new Account();
        account.setId(accountId);
        Course course = new Course();
        course.setId(courseId);

        CourseRegistration registration = new CourseRegistration();
        registration.setCourse(course);
        registration.setAccount(account);
        registration.setAmount(amount);
        registration.setDiscount(discount);
        registration.setFee(feePercent);
        registration.setOrderCode(order);
        registration.setPaymentMethod(paymentMethod);
        registration.setCommissionPercent(commissionPercent);
        registration.setStatus(status);
        CourseRegistration courseRegistration = courseRegistrationRepository.save(registration);

        return courseRegistrationMapper.toResponse(courseRegistration, iCourseService);

    }

    @Override
    public CourseRegistrationResponse update(Integer accountId, Integer courseId, Integer status) {

        // // Thử lấy bản ghi đã tồn tại
        // CourseRegistration courseRegistration = courseRegistrationRepository
        //         .findByCourseIdAndAccountId(courseId, accountId);

        // // Nếu chưa tồn tại → tạo mới → rồi lấy lại từ DB
        // if (courseRegistration == null) {
        //     CourseRegistrationResponse created = create(accountId, courseId, 0.9, "d", "d");

        //     if (created == null || created.getId() == null) {
        //         throw new ResourceNotFoundException("Không thể tạo đăng ký khóa học.");
        //     }

        //     courseRegistration = courseRegistrationRepository.findById(created.getId())
        //             .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy courseRegistration sau khi tạo."));
        // }

        // // Cập nhật status
        // courseRegistration.setStatus(status);

        // // Lưu lại
        // CourseRegistration saved = courseRegistrationRepository.save(courseRegistration);

        // // Trả về DTO
        // return courseRegistrationMapper.toResponse(saved);
        return null;
    }

    @Override
    public CourseRegistrationResponse createForCourseFree(CourseRegistrationForCourseFreeRequest courseFreeRequest) {
        CourseRegistration courseRegistration = new CourseRegistration();
        // kiem tra ton tai
        CourseResponse courseResponse = iCourseService.findById(courseFreeRequest.getCourseId());
        //khoa hoc neu khong mien phi thi khong duoc them
        if(courseResponse.getPrice() != 0){
            return null;
        }

        iAccountService.findById(courseFreeRequest.getAccountId());
        
        // tao moi entity
        Account account = new Account();
        account.setId(courseFreeRequest.getAccountId());
        Course course = new Course();
        course.setId(courseResponse.getId());

        String order = "FREE-" + UUID.randomUUID() + "-" + System.currentTimeMillis();

        // lay commistion percent
        PaginationResponse<CommissionResponse> commissions = iCommissionService.findAll(Pageable.unpaged(), null, null,
                null, null, null);
        double commissionPercent = PaymentUtil.getCommission(commissions.getData());

        courseRegistration.setCourse(course);
        courseRegistration.setAccount(account);
        courseRegistration.setAmount(courseResponse.getPrice());
        courseRegistration.setDiscount(courseResponse.getDiscount());
        courseRegistration.setFee(0);
        courseRegistration.setOrderCode(order);
        courseRegistration.setPaymentMethod("FREE");
        courseRegistration.setCommissionPercent(commissionPercent);
        courseRegistration.setStatus(1);
        
        CourseRegistration registration = courseRegistrationRepository.save(courseRegistration);
        iAccountCourseProgressService.create(registration.getId(), courseResponse.getTotalLessons() != null ? courseResponse.getTotalLessons() : 0);

        return courseRegistrationMapper.toResponse(registration, iCourseService);
        
    }

}
