package com.mvc.service;

import com.mvc.domain.codenote.CodeNote;
import com.mvc.dto.CodeNoteDashBoardResponse;
import com.mvc.dto.CodeNoteResponse;
import com.mvc.dto.CodeNoteUpdateRequest;
import com.mvc.exception.ApiException;
import com.mvc.mapper.CodeNoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CodeNoteService {

    private final CodeNoteMapper codeNoteMapper;

    @Transactional
    public CodeNote createCodeNote(Long problemId, Long userId) {
        // 1. userId 존재 여부 확인
        if (codeNoteMapper.checkUserExists(userId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다. userId: " + userId);
        }

        // 2. problemId 존재 여부 확인
        if (codeNoteMapper.checkProblemExists(problemId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "문제를 찾을 수 없습니다. problemId: " + problemId);
        }

        // 3. 이미 존재하는 CodeNote인지 확인
        CodeNote existingCodeNote = codeNoteMapper.findByUserIdAndProblemId(userId, problemId);
        if (existingCodeNote != null) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "이미 해당 문제에 대한 코드 노트가 존재합니다. userId: " + userId + ", problemId: " + problemId
            );
        }

        // 4. Problem의 title 가져오기
        String problemTitle = codeNoteMapper.getProblemTitle(problemId);

        // 5. CodeNote 객체 생성
        CodeNote codeNote = new CodeNote();
        codeNote.setUserId(userId);
        codeNote.setProblemId(problemId);
        codeNote.setTitle(problemTitle);
        codeNote.setCode("import java.util.*;\n" +
                "import java.io.*;\n" +
                "\n" +
                "// 반드시 클래스 이름을 \"Main\" 으로 유지해주세요.\n" +
                "\n" +
                "class Main {\n" +
                "  public static void main(String[] args) throws IOException {\n" +
                "    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));\n" +
                "    System.out.println(br.readLine());\n" +
                "  }\n" +
                "}");
        codeNote.setMemo("# \uD83D\uDCA1문제에서 구해야 할 것\n" +
                "\n" +
                "문제 조건 : \n" +
                "\n" +
                "---\n" +
                "\n" +
                "- 입력\n" +
                "\n" +
                "- 출력\n" +
                "\n" +
                "\n" +
                "<br>\n" +
                "\n" +
                "# \uD83D\uDCA1알고리즘 설계\n" +
                "<br>\n" +
                "\n" +
                "# \uD83D\uDCA1코드\n" +
                "\n" +
                "```java\n" +
                "여기에 작성\n" +
                "```\n" +
                "<br>\n" +
                "\n" +
                "# \uD83D\uDCA1시간복잡도 \n" +
                "<br>\n" +
                "\n" +
                "# \uD83D\uDCA1 틀린 이유 & 틀린 부분 수정 \n" +
                "ex) 접근방식이 틀림, 시간초과, 메모리초과 \n" +
                "<br>\n" +
                "\n" +
                "# \uD83D\uDCA1 다른 풀이 or 기억할정보 ");
        codeNote.setState("IN_PROGRESS");

        // 6. DB에 저장
        codeNoteMapper.insertCodeNote(codeNote);

        return codeNote;
    }

    public CodeNoteResponse getCodeNote(Long problemId, long userId) {
        // 1. userId 존재 여부 확인
        if (codeNoteMapper.checkUserExists(userId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다. userId: " + userId);
        }

        // 2. problemId 존재 여부 확인
        if (codeNoteMapper.checkProblemExists(problemId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "문제를 찾을 수 없습니다. problemId: " + problemId);
        }

        // 3. 이미 존재하는 CodeNote인지 확인
        CodeNote existingCodeNote = codeNoteMapper.findByUserIdAndProblemId(userId, problemId);
        if (existingCodeNote == null) {
            throw new ApiException(HttpStatus.NOT_FOUND,
                    "이 문제에 대한 코드노트가 없습니다. userId: " + userId + ", problemId: " + problemId
            );
        }

        CodeNoteResponse response = new CodeNoteResponse();
        response.setCode(existingCodeNote.getCode());
        response.setMemo(existingCodeNote.getMemo());
        response.setState(existingCodeNote.getState());
        response.setCreatedAt(existingCodeNote.getCreatedAt());
        response.setUpdatedAt(existingCodeNote.getUpdatedAt());

        return response;
    }

    public CodeNoteResponse updateCodeNote(Long problemId, Long userId, CodeNoteUpdateRequest request) {
        // 1. userId 존재 여부 확인
        if (codeNoteMapper.checkUserExists(userId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다. userId: " + userId);
        }

        // 2. problemId 존재 여부 확인
        if (codeNoteMapper.checkProblemExists(problemId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "문제를 찾을 수 없습니다. problemId: " + problemId);
        }

        // 3. 이미 존재하는 CodeNote인지 확인
        CodeNote existingCodeNote = codeNoteMapper.findByUserIdAndProblemId(userId, problemId);
        if (existingCodeNote == null) {
            throw new ApiException(HttpStatus.NOT_FOUND,
                    "이 문제에 대한 코드노트가 없습니다. userId: " + userId + ", problemId: " + problemId
            );
        }

        // 4. 필드 업데이트
        existingCodeNote.setCode(request.getCode());
        existingCodeNote.setMemo(request.getMemo());
        if (request.getState() != null && !request.getState().isBlank()) {
            existingCodeNote.setState(request.getState());
        }

        // 5. DB 반영
        codeNoteMapper.updateCodeNote(existingCodeNote);

        // 6. 결과 반환 (엔티티를 DTO로 변환)
        CodeNote newCodeNote = codeNoteMapper.findByUserIdAndProblemId(userId, problemId);

        CodeNoteResponse response = new CodeNoteResponse();
        response.setCode(newCodeNote.getCode());
        response.setMemo(newCodeNote.getMemo());
        response.setState(newCodeNote.getState());
        response.setUpdatedAt(newCodeNote.getUpdatedAt());
        response.setCreatedAt(newCodeNote.getCreatedAt());
        return response;
    }

    public void deleteCodeNote(Long problemId, Long userId) {
        // 1. userId 존재 여부 확인
        if (codeNoteMapper.checkUserExists(userId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다. userId: " + userId);
        }

        // 2. problemId 존재 여부 확인
        if (codeNoteMapper.checkProblemExists(problemId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "문제를 찾을 수 없습니다. problemId: " + problemId);
        }

        // 3. 이미 존재하는 CodeNote인지 확인
        CodeNote existingCodeNote = codeNoteMapper.findByUserIdAndProblemId(userId, problemId);
        if (existingCodeNote == null) {
            throw new ApiException(HttpStatus.NOT_FOUND,
                    "이 문제에 대한 코드노트가 없습니다. userId: " + userId + ", problemId: " + problemId
            );
        }

        codeNoteMapper.deleteById(existingCodeNote.getId());
    }

    public List<CodeNoteDashBoardResponse> getAllCodeNotes(Long userId) {
        // 1. userId 존재 여부 확인
        if (codeNoteMapper.checkUserExists(userId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다. userId: " + userId);
        }

        List<CodeNote> list = codeNoteMapper.findAllCodeNotesByUserId(userId);
        List<CodeNoteDashBoardResponse> responseList = new ArrayList<>();

        // 3. 루프를 돌며 직접 변환 (from 메서드 미사용)
        for (CodeNote note : list) {
            CodeNoteDashBoardResponse response = new CodeNoteDashBoardResponse();

            // 생성자나 Setter를 사용하여 수동 매핑
            response.setProblemId(note.getProblemId());
            response.setTitle(note.getTitle());
            response.setState(note.getState());
            response.setCreatedAt(note.getCreatedAt());
            response.setUpdatedAt(note.getUpdatedAt());
            responseList.add(response);
        }
        return responseList;
    }

    public List<CodeNoteDashBoardResponse> getCodeNotesByKeyword(Long userId, String keyword) {
        // 1. userId 존재 여부 확인
        if (codeNoteMapper.checkUserExists(userId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다. userId: " + userId);
        }

        // 2. keyword가 null이거나 빈 문자열인 경우 모든 CodeNote 반환
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCodeNotes(userId);
        }

        // 3. keyword로 필터링된 CodeNote 조회
        List<CodeNote> list = codeNoteMapper.findCodeNotesByUserIdAndKeyword(userId, keyword);
        List<CodeNoteDashBoardResponse> responseList = new ArrayList<>();

        // 4. 루프를 돌며 직접 변환
        for (CodeNote note : list) {
            CodeNoteDashBoardResponse response = new CodeNoteDashBoardResponse();
            response.setProblemId(note.getProblemId());
            response.setTitle(note.getTitle());
            response.setState(note.getState());
            response.setCreatedAt(note.getCreatedAt());
            response.setUpdatedAt(note.getUpdatedAt());

            responseList.add(response);
        }
        return responseList;
    }
}
