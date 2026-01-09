package com.mvc.mapper;

import com.mvc.domain.problem.Problem;
import com.mvc.dto.ProblemEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProblemMapper {

    // 문제 1개 조회
    ProblemEntity findById(@Param("id") Long id);

    // 문제 저장 (problems 테이블)
    int insertProblem(ProblemEntity problem);

    // input 예시들 조회 (문제 ID 기준)
    List<String> findInputExamples(@Param("problemId") Long problemId);

    // output 예시들 조회
    List<String> findOutputExamples(@Param("problemId") Long problemId);

    // input 예시들 일괄 저장
    int insertInputExamples(
            @Param("problemId") Long problemId,
            @Param("examples") List<String> examples
    );

    // output 예시들 일괄 저장
    int insertOutputExamples(
            @Param("problemId") Long problemId,
            @Param("examples") List<String> examples
    );

    // 같은 문제에 대한 예시 전체 삭제 (재크롤링 시 초기화용)
    int deleteInputExamples(@Param("problemId") Long problemId);

    int deleteOutputExamples(@Param("problemId") Long problemId);
}