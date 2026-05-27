package com.course.service.iface;

import com.course.request.LoginRequest;
import com.course.response.JwtResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IAuthService {
    public JwtResponse authenticate(LoginRequest loginRequest, HttpServletResponse response);
    
    public String refreshToken(HttpServletRequest request, HttpServletResponse response);
    
    public void logout(HttpServletRequest request, HttpServletResponse response);
    
    public boolean verifyAccount(String token);
}
