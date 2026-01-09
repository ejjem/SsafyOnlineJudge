package com.mvc.mapper;

import com.mvc.domain.codingtest.CodingTest;
import com.mvc.domain.problem.Problem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CodingTestMapper {
    void createCodingTest(CodingTest codingTest);
    void setTestProblem(@Param("testId") Long testId, @Param("problemId") Long problemId);
    boolean existsByAccessCode(String accessCode);
    CodingTest findByAccessCode(String accessCode);
    List<Long> getProblemNumbersInTest(@Param("testId") Long testId);

    int countTestRecord(@Param("userId") Long userId, @Param("testId") Long testId);
    void insertTestRecord(@Param("userId") Long userId, @Param("testId") Long testId);

    List<CodingTest> findByUserId(Long userId);

    List<Long> findTestProblemIdsByTestId(Long testId);

    void insertInitialTestCodes(@Param("userId") Long userId,
                                @Param("testProblemIds") List<Long> testProblemIds,
                                @Param("initialCode") String initialCode);

    List<String> findUserCodeStringsByTestId(@Param("userId") Long userId, @Param("testId") Long testId);

    Long findTestProblemId(@Param("testId") Long testId, @Param("problemId") Long problemId);

    void updateUserTestCode(@Param("userId") Long userId,
                            @Param("testProblemId") Long testProblemId,
                            @Param("code") String code);
}
