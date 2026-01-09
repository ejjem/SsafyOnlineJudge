package com.security.auth.mapper;

import com.mvc.domain.user.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthUserMapper {
    // 로그인 시 유저 존재 여부 확인
    User findByEmail(@Param("email") String email);
}