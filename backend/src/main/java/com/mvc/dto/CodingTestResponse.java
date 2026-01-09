package com.mvc.dto;

import com.mvc.domain.problem.Problem;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CodingTestResponse {

    private String title;
    private LocalDateTime startTime;
    private Integer examDuration;
    private List<Problem> problems;
    private List<String> codes;
}
