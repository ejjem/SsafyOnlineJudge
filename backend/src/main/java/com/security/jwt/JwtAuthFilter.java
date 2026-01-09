package com.security.jwt;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final AccessTokenProvider accessTokenProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");
        String token = resolveBearerToken(authorization);

        // 토큰이 있고, 유효한 경우에만 인증 정보 세팅 시도
        if (token != null && accessTokenProvider.validate(token)) {
            Claims claims = accessTokenProvider.parseClaims(token);
            String subject = claims.getSubject(); // "123" 같은 userId 문자열

            Long userId = null;
            try {
                userId = Long.valueOf(subject); // DB userId
            } catch (NumberFormatException e) {
                // 잘못된 토큰이면 그냥 인증 정보 세팅 없이 넘어감
            }

            String role = claims.get("role", String.class); // "ADMIN" / "USER"

            // 이미 인증이 설정되어 있지 않고, userId 파싱에 성공한 경우에만 SecurityContext 세팅
            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                String authority = (role == null) ? "ROLE_USER" : "ROLE_" + role;

                var auth = new UsernamePasswordAuthenticationToken(
                        userId,  // principal: Long userId
                        null,
                        List.of(new SimpleGrantedAuthority(authority))
                );
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        // 공통적으로 마지막에 한 번만 호출
        filterChain.doFilter(request, response);
    }

    private String resolveBearerToken(String authorization) {
        if (authorization == null || authorization.isBlank()) return null;
        if (!authorization.startsWith("Bearer ")) return null;
        String token = authorization.substring(7).trim();
        return token.isEmpty() ? null : token;
    }
}