package com.security.auth.controller;

import com.mvc.common.Response;
import com.mvc.dto.MeResponse;
import com.mvc.dto.SignUpRequest;
import com.security.auth.dto.*;
import com.security.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<Response<LoginResponse>> login(@RequestBody LoginRequest req) {
        LoginResponse tokens = authService.login(req.getEmail(), req.getPassword());
        return ResponseEntity.ok(
                Response.<LoginResponse>builder()
                        .message("로그인 성공")
                        .data(tokens)
                        .build()
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<Response<LoginResponse>> refresh(@RequestBody RefreshRequest req) {
        LoginResponse tokens = authService.refresh(req.getRefreshToken());
        return ResponseEntity.ok(
                Response.<LoginResponse>builder()
                        .message("토큰 재발급 성공")
                        .data(tokens)
                        .build()
        );
    }

    /**
     * 로그아웃(현재 세션): 전달받은 refresh 토큰 1개 폐기
     */
    @PostMapping("/logout")
    public ResponseEntity<Response<Void>> logout(@RequestBody LogoutRequest req) {
        authService.logout(req.getRefreshToken());
        return ResponseEntity.ok(
                Response.<Void>builder()
                        .message("로그아웃 성공")
                        .build()
        );
    }

}