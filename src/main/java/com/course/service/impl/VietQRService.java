package com.course.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.course.exception.ResourceNotFoundException;
import com.course.model.Account;
import com.course.payload.PaginationResponse;
import com.course.repository.AccountRepository;
import com.course.response.CommissionResponse;
import com.course.response.CourseRegistrationResponse;
import com.course.response.CourseResponse;
import com.course.service.PaymentNotificationService;
import com.course.service.QrService;
import com.course.service.RedisService;
import com.course.service.iface.IAccountCourseProgressService;
import com.course.service.iface.ICommissionService;
import com.course.service.iface.ICourseRegistrationService;
import com.course.service.iface.ICourseService;
import com.course.service.iface.IVietQRService;
import com.course.util.PaymentUtil;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VietQRService implements IVietQRService {

    private final AccountRepository accountRepository;

    @Autowired
    private QrService qrService;

    @Autowired
    private ICourseService iCourseService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ICourseRegistrationService iCourseRegistrationService;

    @Autowired
    private ICommissionService iCommissionService;

    @Autowired
    private PaymentNotificationService paymentNotificationService;

    @Autowired
    private IAccountCourseProgressService iAccountCourseProgressService;

    @Autowired
    @Lazy
    private TransactionLogService transactionLogService;

    @Override
    public Map<String, Object> createQr(Integer courseId, Integer accountId, String code,
            String host,
            HttpServletRequest request) {

        CourseResponse courseResponse = iCourseService.findById(courseId);
        long time = System.currentTimeMillis();
        String randomPart = UUID.randomUUID().toString()
            .replaceAll("[^a-zA-Z0-9]", "") // bỏ tất cả ký tự đặc biệt
            .substring(0, 8);

        String orderInfo = "ORD" + randomPart + time;
        String createdDate = LocalDateTime.now().toString();
        // phi qr
        double feePercent = 0;

        // lay commistion percent
        PaginationResponse<CommissionResponse> commissions = iCommissionService.findAll(Pageable.unpaged(), null, null,
                null, null, null);
        double commissionPercent = PaymentUtil.getCommission(commissions.getData());

        Map<String, Object> redisOrder = new HashMap<>();
        redisOrder.put("accountId", accountId);
        redisOrder.put("accountTeacherId", courseResponse.getAccountId());
        redisOrder.put("courseId", courseId);
        redisOrder.put("slug", courseResponse.getSlug());
        redisOrder.put("feePercent", feePercent);
        redisOrder.put("orderInfo", orderInfo);
        redisOrder.put("discount", courseResponse.getDiscount());
        redisOrder.put("commissionPercent", commissionPercent);
        redisOrder.put("amount", courseResponse.getPrice());
        redisOrder.put("paymentMethod", "VietQR");
        redisOrder.put("createdDate", createdDate);
        redisService.setWithTTL(orderInfo, redisOrder, 10, TimeUnit.MINUTES);

        Map<String, Object> result = new HashMap<>();
        result.put("status", true);
        result.put("orderInfo", orderInfo);
        return result;
    }

    @Override
    @Transactional
    public String webhook(Map<String, Object> payload) {

        // Lấy thông tin từ JSON
        String content = (String) payload.get("content");
        int transferAmount = (int) payload.get("transferAmount");

        String order = "";
       // tách theo dấu chấm hoặc khoảng trắng
        String[] arr = content.split("[\\.\\s]+");

        if (arr.length > 3) {
            order = arr[3];
        }

        // khong co order đã được tạo
        if (!redisService.hasToken(order)){
            return null;
        }

        Map<String, Object> orderRedis = redisService.getAsMap(order);
        Integer accountId = (int) orderRedis.get("accountId");
        Integer courseId = (int) orderRedis.get("courseId");
        String slug = (String) orderRedis.get("slug");
        double discount = (double) orderRedis.get("discount");
        double commissionPercent = (double) orderRedis.get("commissionPercent");
        double amount = (double) orderRedis.get("amount");
        String paymentMethod = (String) orderRedis.get("paymentMethod");
        double feePercent = (double) orderRedis.get("feePercent");
        String orderInfo = (String) orderRedis.get("orderInfo");
        Integer accountTeacherId = (Integer) orderRedis.get("accountTeacherId");
        double discountAmount = amount * discount / 100;
        // tien tinh toan lai tu amount va discount
        int currentAmount = (int) (amount - discountAmount);

        if (currentAmount == transferAmount) {

            try {

                // luu registration
                CourseRegistrationResponse courseRegistrationResponse = iCourseRegistrationService.create(accountId,
                        courseId, feePercent, orderInfo, paymentMethod, amount, discount, commissionPercent, 1);

                if (courseRegistrationResponse != null) {
                    CourseResponse courseResponse = iCourseService.findById(courseId);
                    // them course progress
                    iAccountCourseProgressService.create(courseRegistrationResponse.getId(),
                            courseResponse.getTotalLessons() != null ? courseResponse.getTotalLessons() : 0);

                    // cap nhat blane teacher
                    // double amountVNPay = 1000000; // VNĐ
                    // double commissionPercent = 5; // %
                    // double feePercent = 2; // %
                    int amountTeacher = (int) (transferAmount - (transferAmount * commissionPercent / 100)
                            - (transferAmount * feePercent / 100));

                    
                        //them log cong tien vao vi giang vien
                        String description = "Thu nhập từ khóa học: " + courseResponse.getTitle();
                        transactionLogService.createTransactionLogForInstructor(accountTeacherId, (double) 
                            amountTeacher, orderInfo, description, courseRegistrationResponse.getId());

                    updateBlanceAccount(accountTeacherId, amountTeacher);

                }

                paymentNotificationService.notifyPaid(orderInfo, slug);
                redisService.deleteToken(orderInfo);
            } catch (Exception e) {
                e.printStackTrace();
                return e.getMessage();
            }
        } else {

            // luu dung order nhung so tien sai ( gia mao hoac sai thong tin )
            iCourseRegistrationService.create(accountId,
                    courseId, feePercent, orderInfo, paymentMethod, transferAmount, discount, commissionPercent, -1);
        }

        return content;
    }

    @Async
    @Override
    public CompletableFuture<Map<String, Object>> generateQr(String orderInfo) {

        Map<String, Object> resultFail = new HashMap<>();

        if (!redisService.hasToken(orderInfo)) {
            resultFail.put("status", false);
            resultFail.put("message", "Không tìm thấy order");
            return CompletableFuture.completedFuture(resultFail);
        }
        ;

        Map<String, Object> order = redisService.getAsMap(orderInfo);
        double amount = (double) order.get("amount");
        String createdDate = (String) order.get("createdDate");
        double discount = (double) order.get("discount");
        double discountAmount = amount * discount / 100;
        // tien tinh toan lai tu amount va discount
        int currentAmount = (int) (amount - discountAmount);

        return qrService.createQr(orderInfo, currentAmount)
                .thenApply(qrBase64 -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("status", true);
                    result.put("amount", currentAmount);
                    result.put("order", orderInfo);
                    result.put("qrBase64", qrBase64);
                    result.put("createDate", createdDate);
                    return result;
                });
    }

    @Transactional
    private void updateBlanceAccount(Integer accountId, int blance) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("not found account id: " + accountId));
        account.setBlance(account.getBlance() + blance);
        accountRepository.save(account);
    }

}
