package com.mvc.dto;

import lombok.Data;

import java.util.List;

@Data
public class CodingTestCodeUpdateRequest {

    private String accessCode;
    private List<CodeProblem> codes;

}
