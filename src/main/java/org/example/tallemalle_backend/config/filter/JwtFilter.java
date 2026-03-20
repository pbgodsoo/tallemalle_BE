package org.example.tallemalle_backend.config.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.tallemalle_backend.driver.auth.model.AuthDriverDetails; // 🌟 기사 객체 import (경로 확인해주세요)
import org.example.tallemalle_backend.user.model.AuthUserDetails;
import org.example.tallemalle_backend.user.model.UserStatus;
import org.example.tallemalle_backend.utils.JwtUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;

    // JWT 검사 제외할 URL
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();

        return path.startsWith("/user/login") ||
                path.equals("/user/signup") ||
                path.startsWith("/user/verify") ||
                path.startsWith("/driver/login") ||
                path.startsWith("/driver/signup");
    }

    // 핵심 로직, 실제 인증 처리 로직, SecurityContext에 유저 정보 저장
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);

        if (token != null) {
            try {
                // JWT에서 정보 꺼내기
                Long idx = jwtUtil.getUserIdx(token);
                String email = jwtUtil.getEmail(token);
                String name = jwtUtil.getName(token);
                String nickname = jwtUtil.getNickname(token);
                String role = jwtUtil.getRole(token);
                UserStatus status = jwtUtil.getStatus(token);

                System.out.println("--- [JwtFilter] Auth Success: " + email + " (" + role + ")");

                Object principal;
                if ("DRIVER".equals(role)) {
                    principal = AuthDriverDetails.builder().idx(idx).email(email).role(role).build();
                } else {
                    principal = AuthUserDetails.builder().idx(idx).email(email).name(name).nickname(nickname).role(role).status(status).build();
                }

                Authentication authentication = new UsernamePasswordAuthenticationToken(principal, null, List.of(new SimpleGrantedAuthority(role)));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                System.err.println("--- [JwtFilter] JWT Parsing Error: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        // 1. Authorization 헤더 확인 (Bearer ...)
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            System.out.println("--- [JwtFilter] Found token in Authorization header");
            return authHeader.substring(7);
        }

        // 2. 쿠키 확인 (ATOKEN)
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (cookie.getName().equals("ATOKEN")) {
                    System.out.println("--- [JwtFilter] Found token in Cookies");
                    return cookie.getValue();
                }
            }
        }

        // 3. Cookie 헤더에서 직접 추출 (nGrinder 대비)
        String cookieHeader = request.getHeader("Cookie");
        if (cookieHeader != null && cookieHeader.contains("ATOKEN=")) {
            System.out.println("--- [JwtFilter] Found token in raw Cookie header");
            int start = cookieHeader.indexOf("ATOKEN=") + 7;
            int end = cookieHeader.indexOf(";", start);
            if (end == -1) end = cookieHeader.length();
            return cookieHeader.substring(start, end);
        }

        System.out.println("--- [JwtFilter] No token found in request: " + request.getRequestURI());
        return null;
    }
}