package com.mvc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CodingTestDashBoardResponse {

    private String title;
    private LocalDateTime startTime;
    private Integer examDuration;
    private String progress;
    private String accessCode;

}
