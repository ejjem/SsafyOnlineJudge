package com.mvc.dto;

import lombok.Data;

@Data
public class ProblemEntity {
    private Long id;
    private String timeLimit;
    private String memoryLimit;
    private String title;
    private String problemContent;
    private String inputContent;
    private String outputContent;
    private String limitContent;
}
