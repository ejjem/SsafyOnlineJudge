package com.mvc.controller;

import com.mvc.common.Response;
import com.mvc.dto.MeResponse;
import com.mvc.dto.SignUpRequest;
import com.mvc.dto.UpdateRequest;
import com.mvc.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<Response<MeResponse>> me(@AuthenticationPrincipal Long userId) {
        MeResponse me = userService.meById(userId);

        return ResponseEntity.ok(
                Response.<MeResponse>builder()
                        .message("내 정보 조회 성공")
                        .data(me)
                        .build()
        );
    }


    @GetMapping("/check-email")
    public ResponseEntity<Response<Void>> checkEmail(@RequestParam String email) {
        userService.checkEmailDuplication(email); // 존재하면 예외 던짐

        return ResponseEntity.ok(
                Response.<Void>builder()
                        .message("사용 가능한 이메일입니다.")
                        .build()
        );
    }

    @PostMapping("/signup")
    public ResponseEntity<Response<Void>> signup(@RequestBody SignUpRequest req) {
        userService.signup(req);
        return ResponseEntity.ok(
                Response.<Void>builder()
                        .message("회원가입 성공")
                        .build()
        );
    }

    @PutMapping("/profile")
    public ResponseEntity<Response<Void>> updateUser(
            @AuthenticationPrincipal Long userId,
            @RequestBody UpdateRequest ureq
    ){
        UpdateRequest req = new UpdateRequest();
        req.setId(userId);
        req.setPassword(ureq.getPassword());
        req.setName(ureq.getName());
        userService.updateUser(req);
        return ResponseEntity.ok(
                Response.<Void>builder()
                        .message("프로필 변경 성공")
                        .build()
        );
    }
}