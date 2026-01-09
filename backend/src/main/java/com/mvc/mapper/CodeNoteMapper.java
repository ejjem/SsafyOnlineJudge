package com.mvc.mapper;

import com.mvc.domain.codenote.CodeNote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CodeNoteMapper {

    // userId와 problemId로 CodeNote 존재 여부 확인
    CodeNote findByUserIdAndProblemId(@Param("userId") Long userId,
                                      @Param("problemId") Long problemId);

    // userId 존재 여부 확인
    int checkUserExists(@Param("userId") Long userId);

    // problemId 존재 여부 확인
    int checkProblemExists(@Param("problemId") Long problemId);

    // Problem의 title 가져오기
    String getProblemTitle(@Param("problemId") Long problemId);

    // CodeNote 생성
    void insertCodeNote(CodeNote codeNote);

    // CodeNote 수정
    void updateCodeNote(CodeNote codeNote);

    // CodeNote 삭제
    void deleteById(Long id);

    // 사용자의 모든 CodeNote 조회
    List<CodeNote> findAllCodeNotesByUserId(@Param("userId") Long userId);

    // 사용자의 검색어 기반 CodeNote 조회
    List<CodeNote> findCodeNotesByUserIdAndKeyword(
            @Param("userId") Long userId,
            @Param("keyword") String keyword
    );


}
