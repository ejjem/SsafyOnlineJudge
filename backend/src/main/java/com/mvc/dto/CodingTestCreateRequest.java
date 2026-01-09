package com.mvc.dto;

import lombok.Data;

import java.util.List;

@Data
public class CodingTestCreateRequest {
    private String title;          // 코딩테스트 제목
    private String startTime;      // 시작 시간 (문자열로 받아 서비스에서 LocalDateTime으로 변환 권장)
    private Integer examDuration;  // 시험 시간 (시간 단위)
    private Integer problemCount;  // 문제 개수
    private List<RandomRequest> problems; // 설정된 문제 상세 리스트
}