package com.security.auth.token;

import com.mvc.exception.ApiException;
import com.security.auth.domain.RefreshToken;
import com.security.auth.mapper.RefreshTokenMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Component
public class RefreshTokenProvider {

    private final RefreshTokenMapper refreshTokenMapper;
    private final SecureRandom random = new SecureRandom();
    private final long refreshExpMs;

    public RefreshTokenProvider(
            RefreshTokenMapper refreshTokenMapper,
            @Value("${jwt.refresh-token-exp-ms}") long refreshExpMs
    ) {
        this.refreshTokenMapper = refreshTokenMapper;
        this.refreshExpMs = refreshExpMs;
        if (refreshExpMs <= 0) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "jwt.refresh-token-exp-ms 설정이 올바르지 않습니다.");
        }
    }

    /** 로그인 시: 새 refresh 발급 + DB(해시) 저장 + 원문 반환 */
    public String createRefreshToken(String userEmail) {
        String raw = generateRawToken();
        String hash = sha256(raw);

        LocalDateTime expiresAt = LocalDateTime.now()
                .plusSeconds(refreshExpMs / 1000);

        refreshTokenMapper.insert(
                RefreshToken.builder()
                        .userEmail(userEmail)
                        .tokenHash(hash)
                        .expiresAt(expiresAt)
                        .build()
        );

        return raw;
    }

    /** refresh 토큰 유효성 검증(원문 -> 해시 -> DB 조회) 후 row 반환 */
    public RefreshToken verify(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "리프레시 토큰이 존재하지 않습니다.");
        }

        String hash = sha256(rawRefreshToken);
        RefreshToken saved = refreshTokenMapper.findValidByHash(hash);

        if (saved == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "리프레시 토큰이 유효하지 않습니다.");
        }

        return saved;
    }

    /** refresh 회전: 기존 refresh 폐기 + 새 refresh 발급 */
    public String rotate(String rawRefreshToken) {
        RefreshToken saved = verify(rawRefreshToken);

        int updated = refreshTokenMapper.revokeById(saved.getId());
        if (updated == 0) {
            // 이미 사용된(회전된) 토큰이거나, 상태가 비정상
            throw new ApiException(HttpStatus.UNAUTHORIZED, "이미 사용된 리프레시 토큰입니다.");
        }

        return createRefreshToken(saved.getUserEmail());
    }

    public void revokeOne(String rawRefreshToken) {
        RefreshToken saved = verify(rawRefreshToken);
        int updated = refreshTokenMapper.revokeById(saved.getId());
        if (updated == 0) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "이미 폐기된 리프레시 토큰입니다.");
        }
    }

    /** 특정 유저의 refresh 전부 폐기(강제 로그아웃/전체 로그아웃 등) */
    public void revokeAll(String userEmail) {
        refreshTokenMapper.revokeAllByUserEmail(userEmail);
    }

    // ----------------- 내부 유틸 -----------------

    private String generateRawToken() {
        byte[] bytes = new byte[64]; // 512-bit
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "토큰 해시 처리 중 오류가 발생했습니다.", e);
        }
    }
}