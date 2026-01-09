package com.mvc.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MeResponse {
    private final String email;
    private final String name;
    private final String role;
}