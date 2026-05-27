package com.course.service.impl;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.course.exception.AccountLockedException;
import com.course.exception.ResourceNotFoundException;
import com.course.model.Account;
import com.course.model.UserDetailsImpl;
import com.course.repository.AccountRepository;
import com.course.request.LoginRequest;
import com.course.response.JwtResponse;
import com.course.service.JwtService;
import com.course.service.RedisService;
import com.course.service.iface.IAuthService;
import com.course.util.S3Util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService{
	private final JwtService jwtService;
    private final RedisService redisService;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final S3Util s3Util;

    @Override
    public JwtResponse authenticate(LoginRequest loginRequest, HttpServletResponse response) {
        UserDetailsImpl userDetails = (UserDetailsImpl) userDetailsService.loadUserByUsername(loginRequest.getEmail());
        if (userDetails == null) {
        	throw new BadCredentialsException("Invalid email or password");
        }

        Account account = userDetails.getAccount();
        
        if (account.isActive() == false ) {
        	throw new AccountLockedException("Account is blocked or inactive. Please contact admin.");
        }
        
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        String jwtToken = jwtService.generateAccessToken(account.getEmail(), account.getRole().getRoleName());
        String refreshToken = jwtService.generateRefreshToken(account.getEmail());

        Cookie refreshTokenCookie = getRefreshTokenCookie(refreshToken);
        response.addCookie(refreshTokenCookie);

        String roleName = account.getRole().getRoleName();
        String avatar =  account.getAvatarUrl()!= null? s3Util.generatePresignedGetUrl(account.getAvatarUrl()).toString(): null;

        return new JwtResponse(
                jwtToken,
                account.getId(),
                account.getFullname(),
                account.getEmail(),
                roleName,
                account.getProvider(),
                avatar
        );
    }
    
    @Transactional
    public boolean verifyAccount(String token) {
        try {
            String accountIdStr = jwtService.getAccountIdFromVerificationToken(token);
            Integer accountId = Integer.parseInt(accountIdStr);
            Account account = accountRepository.findById(accountId)
            		.orElseThrow(() -> new ResourceNotFoundException("Account not found!"));
            		

            if (account.isActive()) {
                return true;
            }
            account.setActive(true);
            accountRepository.save(account);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String refreshToken(HttpServletRequest request, HttpServletResponse response) {
    	var refreshTokenCookie = Arrays.stream(request.getCookies() != null ? request.getCookies() : new Cookie[0])
    	        .filter(cookie -> "refresh_token".equals(cookie.getName()))
    	        .findFirst()
    	        .orElse(null);
        if (refreshTokenCookie == null) return null;
        
        var currentRefreshToken = refreshTokenCookie.getValue();
        if (redisService.hasToken(currentRefreshToken))
            return null;

        invalidateToken(currentRefreshToken);

        if (jwtService.validateToken(currentRefreshToken)) {
        	var username = jwtService.getUsernameFromRefreshToken(currentRefreshToken);
            var role = jwtService.extractRole(currentRefreshToken);
            String jwtToken = jwtService.generateAccessToken(username, role);
            String newRefreshToken = jwtService.generateRefreshToken(username);
            refreshTokenCookie = getRefreshTokenCookie(newRefreshToken);
            response.addCookie(refreshTokenCookie);
            return jwtToken;
        }
        return null;
    }
    
    
    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        var refreshTokenCookie = Arrays.stream(request.getCookies())
                .filter(cookie -> cookie.getName().equals("refresh_token"))
                .findFirst().orElseThrow();

        var token = request.getHeader("Authorization").substring(7);
        log.info("Token value from request: {}", token);
        invalidateToken(token);
        invalidateToken(refreshTokenCookie.getValue());
        invalidateRefreshTokenCookie(response, refreshTokenCookie);
    }

    private void invalidateToken(String token) {
        long expirationTimeInMilliseconds = jwtService.getExpirationDateFromToken(token).getTime() - System.currentTimeMillis();
        log.info("Invalidating token with remaining TTL: {} ms", expirationTimeInMilliseconds);
        if (expirationTimeInMilliseconds > 0L) {
            redisService.setTokenWithTTL(token, "blacklisted", expirationTimeInMilliseconds, TimeUnit.MILLISECONDS);
        }
    }
    

    
    private Cookie getRefreshTokenCookie(String token) {
        var cookieMaxAge = (int) ((jwtService.getExpirationDateFromToken(token).getTime() - System.currentTimeMillis()) / 1000);
        if (cookieMaxAge < 0) cookieMaxAge = 0;
        Cookie refreshTokenCookie = new Cookie("refresh_token", token);
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(true);
        refreshTokenCookie.setPath("/");
        refreshTokenCookie.setMaxAge(cookieMaxAge);
        return refreshTokenCookie;
    }

    private void invalidateRefreshTokenCookie(HttpServletResponse response, Cookie refreshTokenCookie) {
        refreshTokenCookie.setMaxAge(0);
        refreshTokenCookie.setPath("/");
        response.addCookie(refreshTokenCookie);
    }


}
