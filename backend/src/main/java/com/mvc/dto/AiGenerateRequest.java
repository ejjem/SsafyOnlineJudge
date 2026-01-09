package com.mvc.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class AiGenerateRequest {
    @NotBlank
    private String text;
}
