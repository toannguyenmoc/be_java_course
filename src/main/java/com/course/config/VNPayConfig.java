package com.course.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
public class VNPayConfig {
    @Value("${vnp.tmn-code}")
    private String tmnCode;

    @Value("${vnp.hash-secret}")
    private String hashSecret;

    @Value("${vnp.pay-url}")
    private String payUrl;

    @Value("${vnp.return-url}")
    private String returnUrl;

    @Value("${vnp.version}")
    private String version;

    @Value("${vnp.command}")
    private String command;

    @Value("${vnp.curr-code}")
    private String currCode;

    @Value("${vnp.locale}")
    private String locale;

    @Value("${vnp.fee}")
    private double fee;
}
