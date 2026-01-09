package com.mvc.dto;

import lombok.Data;

@Data
public class CodeNoteUpdateRequest {
    String code;
    String memo;
    String state;
}
