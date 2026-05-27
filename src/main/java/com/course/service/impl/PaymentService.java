package com.course.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.config.VNPayConfig;
import com.course.exception.ResourceNotFoundException;
import com.course.model.Account;
import com.course.payload.PaginationResponse;
import com.course.repository.AccountRepository;
import com.course.response.CommissionResponse;
import com.course.response.CourseRegistrationResponse;
import com.course.response.CourseResponse;
import com.course.service.RedisService;
import com.course.service.VNPayService;
import com.course.service.iface.IAccountCourseProgressService;
import com.course.service.iface.ICommissionService;
import com.course.service.iface.ICourseRegistrationService;
import com.course.service.iface.ICourseService;
import com.course.service.iface.IPaymentService;
import com.course.util.PaymentUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService implements IPaymentService {

    private final AccountRepository accountRepository;

    @Autowired
    private VNPayService vnPayService;

    @Autowired
    private ICourseService iCourseService;

    @Autowired
    private VNPayConfig vnPayConfig;

    @Autowired
    private ICourseRegistrationService iCourseRegistrationService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ICommissionService iCommissionService;

    @Autowired
    private IAccountCourseProgressService iAccountCourseProgressService;

    @Autowired
    @Lazy
    private TransactionLogService transactionLogService;

    @Override
    public String createOrder(Integer courseId, Integer accountId, String code, String host,
            HttpServletRequest request) {
        CourseResponse courseResponse = iCourseService.findById(courseId);
        //url redirect fe
        String redirectUrlFe = host + "/course/"+courseResponse.getSlug();
        long time = System.currentTimeMillis();
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 4);
        String orderInfo = "ORD-VNPay" + time + randomPart;
        // phi vnpay
        double feePercent = vnPayConfig.getFee();
        // CourseRegistrationResponse registrationResponse = iCourseRegistrationService.create(accountId, courseId, feePercent, orderInfo, "VNPay" );
        
        double discountAmount = courseResponse.getPrice() * courseResponse.getDiscount() / 100;
        int amount = (int) (courseResponse.getPrice() - discountAmount);

        // lay commistion percent
        PaginationResponse<CommissionResponse> commissions = iCommissionService.findAll(Pageable.unpaged(), null, null, null, null, null);
        double commissionPercent = PaymentUtil.getCommission(commissions.getData());

        Map<String, Object> redisOrder = new HashMap<>();
        redisOrder.put("accountId", accountId);
        redisOrder.put("courseId", courseId);
        redisOrder.put("feePercent", feePercent);
        redisOrder.put("orderInfo", orderInfo);
        redisOrder.put("discount", courseResponse.getDiscount());
        redisOrder.put("commissionPercent", commissionPercent);
        redisOrder.put("amount", courseResponse.getPrice());
        redisOrder.put("paymentMethod", "VNPay");
        redisOrder.put("accountTeacherId", courseResponse.getAccountId());

        redisService.setWithTTL(orderInfo, redisOrder, 15, TimeUnit.MINUTES);


        String url = vnPayService.createOrder(amount, orderInfo, redirectUrlFe, request);
        return url;
    }

    @Override
    @Transactional
    public int orderReturn(HttpServletRequest request) {

        int result = vnPayService.orderReturn(request);
        String orderInfo = request.getParameter("vnp_OrderInfo");
        int amountVNPay = Integer.parseInt(request.getParameter("vnp_Amount")) / 100; 
        if(!redisService.hasToken(orderInfo)){
            return 00;
        }
        Map<String, Object> map = redisService.getAsMap(orderInfo);
        Integer accountId = (int) map.get("accountId");
        Integer courseId = (int) map.get("courseId");                       
        double discount = (double) map.get("discount");
        double commissionPercent = (double) map.get("commissionPercent");
        double amount = (double) map.get("amount");                      
        String paymentMethod = (String) map.get("paymentMethod");     
        double feePercent = (double) map.get("feePercent");
        Integer accountTeacherId = (Integer) map.get("accountTeacherId");


        double discountAmount = amount * discount / 100;
        //tien tinh toan lai tu amount va discount
        int currentAmount = (int) (amount - discountAmount);


        // result: 1 = thành công, 0 = thất bại, -1 = nghi ngờ giả mạo
        switch (result) {
            case 1:

                    // Cập nhật trạng thái giao dịch thành công
                    if(currentAmount == amountVNPay){

                        CourseRegistrationResponse courseRegistrationResponse = iCourseRegistrationService.create(accountId, 
                            courseId, feePercent, orderInfo, paymentMethod, amount, discount, commissionPercent, 1);

                        if(courseRegistrationResponse != null){
                            CourseResponse courseResponse = iCourseService.findById(courseId);
                            //them course progress
                            iAccountCourseProgressService.create(courseRegistrationResponse.getId(), courseResponse.getTotalLessons() != null ? courseResponse.getTotalLessons() : 0);
                            //cap nhat blane teacher


                        // double amountVNPay = 1000000; // VNĐ
                        // double commissionPercent = 5; // %
                        // double feePercent = 0; // %
                        int amountTeacher = (int) (amountVNPay - (amountVNPay * commissionPercent / 100) - (amountVNPay * feePercent / 100));


                        //them log cong tien vao vi giang vien
                        String description = "Thu nhập từ khóa học: " + courseResponse.getTitle();
                        transactionLogService.createTransactionLogForInstructor(accountTeacherId, (double) 
                            amountTeacher, orderInfo, description, courseRegistrationResponse.getId());

                        updateBlanceAccount(accountTeacherId, amountTeacher);
                        }
                        redisService.deleteToken(orderInfo);

                    }else{
                        // so tien khong khop voi tien duoc tinh ra tu hien tai
                        // luu so tien tu vnp da thanh toan
                        // iCourseRegistrationService.create(accountId, 
                        //     courseId, feePercent, orderInfo, paymentMethod, amountVNPay, discount, commissionPercent, -1);
                    }
                return 1;
            case 0:
                    redisService.deleteToken(orderInfo);
                return 0;
            case -1:
                    // redisService.deleteToken(orderInfo);
                return -1;
            default:
                return 0;
        }
    }
    @Transactional
    private boolean updateBlanceAccount(Integer accountId, int blance){
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new ResourceNotFoundException("not found account id: "+ accountId));
        account.setBlance(account.getBlance() + blance);
        accountRepository.save(account);
        return true;
    }

}
