package com.course.service.iface;

import jakarta.servlet.http.HttpServletRequest;

public interface IPaymentService {

    String createOrder(Integer courseId, Integer accountId, String code, String host, HttpServletRequest request);
    int orderReturn(HttpServletRequest request);

}
