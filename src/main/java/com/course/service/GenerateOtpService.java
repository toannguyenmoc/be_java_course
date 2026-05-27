package com.course.service;

import java.util.Random;

import org.springframework.stereotype.Service;

@Service
public class GenerateOtpService {

    public String generateOtp() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(900000) + 100000);
    }
}
