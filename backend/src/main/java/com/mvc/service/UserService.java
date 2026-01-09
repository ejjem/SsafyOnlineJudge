package com.mvc.service;

import com.mvc.domain.user.User;
import com.mvc.dto.UpdateRequest;
import com.mvc.exception.ApiException;
import com.mvc.mapper.UserMapper;
import com.mvc.dto.MeResponse;
import com.mvc.dto.SignUpRequest;
import com.security.jwt.AccessTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
@RequiredArgsConstructor
public class UserService {

    private final AccessTokenProvider accessTokenProvider;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 로그인: (1) 사용자 조회 (2) 비밀번호 검증 (3) access 발급 (4) refresh 발급+저장
     */

    @Transactional(readOnly = true)
    public MeResponse me(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "액세스 토큰이 존재하지 않습니다.");
        }
        if (!accessTokenProvider.validate(accessToken)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "액세스 토큰이 유효하지 않습니다.");
        }

        Long id = Long.valueOf(accessTokenProvider.parseClaims(accessToken).getSubject());

        var user = userMapper.findById(id);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "사용자 정보를 찾을 수 없습니다.");
        }

        return MeResponse.builder()
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getUserRole().name())
                .build();
    }

    @Transactional(readOnly = true)
    public MeResponse meById(Long id) {
        if (id == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        User user = userMapper.findById(id);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "사용자 정보를 찾을 수 없습니다.");
        }
        return MeResponse.builder()
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getUserRole().name())
                .build();
    }

    @Transactional(readOnly = true)
    public void checkEmailDuplication(String email) {
        if (email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "이메일을 입력해 주세요.");
        }

        int count = userMapper.checkEmailDuplication(email);
        if (count > 0) {
            // 이미 존재하는 이메일이면 409
            throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");
        }
    }

    @Transactional
    public void signup(SignUpRequest req) {
        if (req.getEmail() == null || req.getEmail().isBlank()
                || req.getName() == null || req.getName().isBlank()
                || req.getPassword() == null || req.getPassword().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "이메일, 이름, 비밀번호는 필수입니다.");
        }

        // 1) 이메일 중복 체크
        int count = userMapper.checkEmailDuplication(req.getEmail());
        if (count > 0) {
            // 이미 존재하는 이메일이면 409
            throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");
        }
        // 2) 비밀번호 암호화
        String encodedPw = passwordEncoder.encode(req.getPassword());

        // 3) User 엔티티/DTO 생성해서 mapper.insert 호출
        User user = new com.mvc.domain.user.User();
        user.setEmail(req.getEmail());
        user.setName(req.getName());
        user.setPassword(encodedPw);
        // 기본 권한
        user.setUserRole(com.mvc.domain.user.UserRole.USER);

        userMapper.insertUser(user);
    }

    @Transactional
    public void updateUser(UpdateRequest req){
        User existingUser = userMapper.findById(req.getId());

        // 유효성 검사를 통한 업데이트 여부 확인
        boolean isPasswordUpdated = false;
        boolean isNameUpdated = false;

        // 비밀번호가 공백이 아니고 기존 비밀번호와 다르면 비밀번호 업데이트
        if (req.getPassword() != null && !req.getPassword().isBlank() && !req.getPassword().equals(existingUser.getPassword())) {
            req.setPassword(passwordEncoder.encode(req.getPassword()));  // 비밀번호 암호화
            isPasswordUpdated = true;
        }

        // 유저 이름이 공백이 아니고 기존 이름과 다르면 이름 업데이트
        if (req.getName() != null && !req.getName().isBlank() && !req.getName().equals(existingUser.getName())) {
            isNameUpdated = true;
        }

        // 비밀번호와 이름이 모두 변경되어야 할 경우 업데이트
        if (isPasswordUpdated && isNameUpdated) {
            userMapper.updatePasswordAndName(req);
        }
        // 비밀번호만 변경된 경우
        else if (isPasswordUpdated) {
            userMapper.updatePassword(req);
        }
        // 이름만 변경된 경우
        else if (isNameUpdated) {
            userMapper.updateName(req);
        }
    }
}