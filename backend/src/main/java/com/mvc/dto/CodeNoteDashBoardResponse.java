package com.mvc.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CodeNoteDashBoardResponse {
    private Long problemId;
    private String title;
    private String state;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}