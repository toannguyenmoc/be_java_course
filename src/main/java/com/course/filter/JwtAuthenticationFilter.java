package com.course.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.course.service.JwtService;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 1. Kiểm tra Header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
             System.out.println("⚠️ Request không có Token hoặc sai format header: " + request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }

        try {
            jwt = authHeader.substring(7);
            userEmail = jwtService.getUsernameFromAccessToken(jwt);
            
             System.out.println("🔹 Token received for User: " + userEmail);
            

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                // 2. Load User từ DB
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
                
                
                 System.out.println("🔹 User Authorities: " + userDetails.getAuthorities()); 
                // ----------------------------------------

                // 3. Validate Token
                if (jwtService.validateToken(jwt)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // 4. Set Authentication thành công
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                     System.out.println("✅ Authentication set successfully for: " + userEmail);
                } else {
                    System.err.println("❌ Token validation failed for user: " + userEmail);
                }
            }

            filterChain.doFilter(request, response);

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            System.out.println("❌ Token Expired: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Token expired\", \"message\": \"" + e.getMessage() + "\"}");

        } catch (Exception e) {
            // --- SỬA LẠI CHỖ NÀY ĐỂ THẤY LỖI THẬT ---
            System.err.println("🔥 Exception in JwtFilter: ");
            e.printStackTrace(); 
            
            response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403
            response.setContentType("application/json");
            // Trả về message lỗi thật để Frontend biết đường lần
            response.getWriter().write("{\"error\": \"Authentication Error\", \"details\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return path.startsWith("/api/qr/callback");
    }
}