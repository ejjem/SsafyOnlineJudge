package com.security.jwt;

import com.mvc.exception.ApiException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class AccessTokenProvider {

    private final Key key;
    private final long expMs;

    public AccessTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-exp-ms}") long expMs
    ) {
        //secret 키 검증
        if (secret == null || secret.isBlank() ||
                secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "JWT 시크릿 설정이 올바르지 않습니다. (jwt.secret 또는 JWT_SECRET 확인 필요)"
            );
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expMs = expMs;
    }

    //AccessToken 생성, subject는 userId
    public String createAccessToken(Long userId, String email, String role) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + expMs);

        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("role", role)
                .claim("email", email)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // token 유효성 검사
    public boolean validate(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 검증 + 파싱을 하고, 페이로드(Claims)만 꺼내서 반환하는 메서드.
    public Claims parseClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
    }
}