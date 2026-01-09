package com.mvc.domain.codingtest;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CodingTest {

    private Long id;
    private String title;
    private LocalDateTime startTime;
    private Integer examDuration;
    private String accessCode;

}