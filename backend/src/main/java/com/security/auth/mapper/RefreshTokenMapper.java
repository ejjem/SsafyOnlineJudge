package com.security.auth.mapper;

import com.security.auth.domain.RefreshToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RefreshTokenMapper {
    int insert(RefreshToken token);

    RefreshToken findValidByHash(@Param("tokenHash") String tokenHash);

    int revokeById(@Param("id") Long id);

    int revokeAllByUserEmail(@Param("userEmail") String userEmail);
}