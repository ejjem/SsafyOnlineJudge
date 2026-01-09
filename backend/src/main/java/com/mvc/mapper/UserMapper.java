package com.mvc.mapper;

import com.mvc.domain.user.User;
import com.mvc.dto.UpdateRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    // 중복 이메일 여부 확인
    int checkEmailDuplication(@Param("email") String email);
    // 로그인 이후 유저 본인의 정보를 받아오기
    User findById(@Param("UserId") Long id);
    // 회원가입
    int insertUser(User user);
    // 유저 정보 업데이트
    int updatePasswordAndName(UpdateRequest req);
    int updatePassword(UpdateRequest req);
    int updateName(UpdateRequest req);
}