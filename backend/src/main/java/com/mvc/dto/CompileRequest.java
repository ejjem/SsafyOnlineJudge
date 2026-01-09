package com.mvc.dto;

import lombok.Data;

@Data
public class CompileRequest {
    private String code;
    private String stdin;
}