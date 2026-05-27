package com.course.util;

import com.course.model.Account;
import com.course.model.UserDetailsImpl;
import com.course.response.JwtResponse;
import com.course.service.JwtService;
import com.course.service.impl.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;
    private final AccountService accountService;
    private final S3Util s3Util;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
    	try {
            Object principal = authentication.getPrincipal();
            String email;
            String fullname;

            if (principal instanceof UserDetailsImpl userDetails) {
                Account account = userDetails.getAccount();
                email = account.getEmail();
                fullname = account.getFullname();
            } else if (principal instanceof DefaultOidcUser oidcUser) {
                email = oidcUser.getEmail();
                fullname = oidcUser.getFullName();
            } else if (principal instanceof DefaultOAuth2User oauth2User) {
                email = (String) oauth2User.getAttributes().get("email");
                fullname = (String) oauth2User.getAttributes().get("name");
            } else {
                throw new IllegalStateException("Unknown principal type: " + principal.getClass());
            }

            Account account = accountService.findOrCreateAccount(email, fullname);
            
            String jwtToken = jwtService.generateAccessToken(account.getEmail(), account.getRole().getRoleName());
            String refreshToken = jwtService.generateRefreshToken(account.getEmail());
            Cookie refreshTokenCookie = getRefreshTokenCookie(refreshToken);
            response.addCookie(refreshTokenCookie);

            String roleName = account.getRole() != null ? account.getRole().getRoleName() : "STUDENT";
            String avatar = account.getAvatarUrl() != null ? s3Util.generatePresignedGetUrl(account.getAvatarUrl()).toString() : null;
            
            JwtResponse jwtResponse = new JwtResponse(
                    jwtToken, account.getId(), account.getFullname(),
                    account.getEmail(), roleName, account.getProvider(), avatar
            );
            
            String jsonResponse = objectMapper.writeValueAsString(jwtResponse);
            String encodedResponse = Base64.getUrlEncoder().encodeToString(jsonResponse.getBytes(StandardCharsets.UTF_8));

            String redirectUrl = "http://localhost:5173/oauth2/redirect?data=" + encodedResponse;
            response.sendRedirect(redirectUrl);

        } catch (RuntimeException e) {
           
            String errorMessage = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            String errorRedirectUrl = "http://localhost:5173/login?error=" + errorMessage;
            
            System.err.println("OAuth2 Login Error: " + e.getMessage());
            response.sendRedirect(errorRedirectUrl);
        }
    }

    private Cookie getRefreshTokenCookie(String token) {
        var cookieMaxAge = (int) (jwtService.getExpirationDateFromToken(token).getTime() - System.currentTimeMillis()) / 1000;
        if (cookieMaxAge < 0)
            cookieMaxAge = 0;
        Cookie refreshTokenCookie = new Cookie("refresh_token", (String) token);
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(true); 
        refreshTokenCookie.setPath("/");
        refreshTokenCookie.setMaxAge(cookieMaxAge);
        return refreshTokenCookie;
    }
}
