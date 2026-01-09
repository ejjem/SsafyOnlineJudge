package com.mvc.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CodeNoteResponse {
    String code;
    String memo;
    String state;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
