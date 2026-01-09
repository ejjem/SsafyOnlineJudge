package com.mvc.domain.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {
    private Long id;
    private String email;
    private String name;
    private String password;   // 해시값(BCrypt)
    private UserRole userRole; // DB: user_role
}