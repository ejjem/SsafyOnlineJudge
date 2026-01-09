package com.mvc.domain.codenote;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CodeNote {
    private Long id;
    private Long userId;
    private Long problemId;
    private String title;
    private String code;
    private String memo;
    private String state;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
