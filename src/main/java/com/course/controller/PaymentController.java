package com.course.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.service.iface.IPaymentService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private IPaymentService paymentService;

    // Tạo đơn thanh toán test
    @GetMapping("/vnpay")
    public ResponseEntity<String> testPayment(
            @RequestParam(name = "courseId") Integer courseId,
            @RequestParam(name = "accountId") Integer accountId,
            @RequestParam(name = "discountCode", required = false) String discountCode,
            @RequestParam(name = "host") String host,
            HttpServletRequest request) {

        String url = paymentService.createOrder(courseId, accountId, discountCode, host, request);
        return ResponseEntity.ok(url);
    }

    @GetMapping("/vnpay-return")
    public void vnpayReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        paymentService.orderReturn(request);

        // Lấy URL trang trước khi thanh toán
        String redirectUrl = request.getParameter("redirectUrl");
        response.sendRedirect(redirectUrl);
    }

}
