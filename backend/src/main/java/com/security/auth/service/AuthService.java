package com.security.auth.service;

import com.mvc.exception.ApiException;
import com.security.auth.domain.RefreshToken;
import com.security.auth.dto.LoginResponse;
import com.security.auth.mapper.AuthUserMapper;
import com.security.auth.token.RefreshTokenProvider;
import com.security.jwt.AccessTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccessTokenProvider accessTokenProvider;
    private final RefreshTokenProvider refreshTokenProvider;
    private final AuthUserMapper authUserMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 로그인: (1) 사용자 조회 (2) 비밀번호 검증 (3) access 발급 (4) refresh 발급+저장
     */
    @Transactional
    public LoginResponse login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "이메일과 비밀번호는 필수입니다.");
        }

        var user = authUserMapper.findByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        String access = accessTokenProvider.createAccessToken(
                user.getId(),
                user.getEmail(),
                user.getUserRole().name()
        );

        String refresh = refreshTokenProvider.createRefreshToken(user.getEmail());

        return LoginResponse.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .build();
    }

    /**
     * 토큰 재발급: (1) refresh 검증 (2) 사용자 재조회 (3) refresh 회전 (4) 새 access 발급
     */
    @Transactional
    public LoginResponse refresh(String rawRefreshToken) {
        // 1) refresh 토큰 DB 검증(원문->해시->조회)
        RefreshToken saved = refreshTokenProvider.verify(rawRefreshToken);

        // 2) role 최신값을 위해 유저 재조회(권장)
        var user = authUserMapper.findByEmail(saved.getUserEmail());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "사용자 정보를 찾을 수 없습니다.");
        }

        // 3) refresh 회전(기존 폐기 + 새 refresh 저장/반환)
        String newRefresh = refreshTokenProvider.rotate(rawRefreshToken);

        // 4) 새 access 발급
        String newAccess = accessTokenProvider.createAccessToken(
                user.getId(),
                user.getEmail(),
                user.getUserRole().name()
        );

        return LoginResponse.builder()
                .accessToken(newAccess)
                .refreshToken(newRefresh)
                .build();
    }

    /**
     * 전체 로그아웃(모든 세션 만료): refresh 전부 폐기
     */
    @Transactional
    public void logoutAll(String userEmail) {
        if (userEmail == null || userEmail.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "userEmail이 필요합니다.");
        }
        refreshTokenProvider.revokeAll(userEmail);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenProvider.revokeOne(rawRefreshToken);
    }

}