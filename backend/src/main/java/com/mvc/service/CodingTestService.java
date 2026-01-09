package com.mvc.service;

import com.mvc.domain.codingtest.CodingTest;
import com.mvc.domain.problem.Problem;
import com.mvc.dto.*;
import com.mvc.exception.ApiException;
import com.mvc.mapper.CodingTestMapper;
import com.mvc.mapper.ProblemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CodingTestService {

    private final CodingTestMapper codingTestMapper;
    private final ProblemService problemService;

    @Transactional
    public CodingTest createCodingTest(CodingTestCreateRequest req) {
        // 1. LocalDateTime 변환
        LocalDateTime start = LocalDateTime.parse(req.getStartTime());

        // 2. 유일한 accessCode 생성 (중복 체크 포함)
        String accessCode = generateUniqueAccessCode();

        // 3. 도메인 객체 생성
        CodingTest codingTest = new CodingTest();
        codingTest.setTitle(req.getTitle());
        codingTest.setStartTime(start);
        codingTest.setExamDuration(req.getExamDuration());
        codingTest.setAccessCode(accessCode);

        // 4. DB 저장
        codingTestMapper.createCodingTest(codingTest);

        return codingTest;
    }

    // 유일한 액세스 코드 생성 (중복 방지)
    private String generateUniqueAccessCode() {
        String accessCode;
        int attempts = 0;
        final int MAX_ATTEMPTS = 10;

        do {
            accessCode = generateRandomAccessCode();
            attempts++;

            if (attempts >= MAX_ATTEMPTS) {
                throw new RuntimeException("액세스 코드 생성에 실패했습니다.");
            }
        } while (codingTestMapper.existsByAccessCode(accessCode));

        return accessCode;
    }

    // 랜덤 코드 생성
    private String generateRandomAccessCode() {
        // 방법 1: SecureRandom 사용 (더 안전)
        SecureRandom random = new SecureRandom();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder(8);

        for (int i = 0; i < 8; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }

        return code.toString();
    }

    public void setTestProblem(CodingTest test, CodingTestCreateRequest req) {
        for (RandomRequest random : req.getProblems()) {
            int problemNumber = problemService.selectByRandom(random.getTier(), random.getAlgo());
            Problem problem = problemService.getProblem((long) problemNumber);
            codingTestMapper.setTestProblem(test.getId(), problem.getId());
        }
    }

    public CodingTestResponse getCodingTest(String accessCode, Long userId) {
        CodingTest codingTest = codingTestMapper.findByAccessCode(accessCode);

        // 1. 코테 존재 여부 확인
        if (codingTest == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "존재하지 않는 테스트 코드입니다.");
        }

        // 2. 최초 접근 시 응시 기록 및 초기 코드 생성
        int recordCount = codingTestMapper.countTestRecord(userId, codingTest.getId());
        if (recordCount == 0) {
            codingTestMapper.insertTestRecord(userId, codingTest.getId());

            List<Long> testProblemIds = codingTestMapper.findTestProblemIdsByTestId(codingTest.getId());
            if (testProblemIds != null && !testProblemIds.isEmpty()) {
                String initialCode = "import java.util.*;\n" +
                        "import java.io.*;\n" +
                        "\n" +
                        "// 반드시 클래스 이름을 \"Main\" 으로 유지해주세요.\n" +
                        "\n" +
                        "class Main {\n" +
                        "  public static void main(String[] args) throws IOException {\n" +
                        "    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));\n" +
                        "    System.out.println(br.readLine());\n" +
                        "  }\n" +
                        "}";
                codingTestMapper.insertInitialTestCodes(userId, testProblemIds, initialCode);
            }
        }

        // 3. 응시 시간 확인
        if (LocalDateTime.now().isBefore(codingTest.getStartTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "현재 응시 가능한 시간이 아닙니다: [" + codingTest.getTitle() + "]");
        }

        // 4. 응답 객체 구성
        CodingTestResponse res = new CodingTestResponse();
        res.setTitle(codingTest.getTitle());
        res.setStartTime(codingTest.getStartTime());
        res.setExamDuration(codingTest.getExamDuration());

        // 문제 정보 리스트 구성
        res.setProblems(new ArrayList<>());
        List<Long> problemNumbers = codingTestMapper.getProblemNumbersInTest(codingTest.getId());
        for (Long problemNumber : problemNumbers) {
            res.getProblems().add(problemService.getProblem(problemNumber));
        }

        // 유저의 저장된 코드 리스트 (List<String>) 구성
        // 정렬 순서를 보장하여 반환하므로 프론트엔드에서 문제 리스트(res.problems)와 인덱스를 매칭할 수 있습니다.
        List<String> userCodes = codingTestMapper.findUserCodeStringsByTestId(userId, codingTest.getId());
        res.setCodes(userCodes);

        return res;
    }

    public void updateCodingTestCodes(Long userId, CodingTestCodeUpdateRequest req) {
        // 1. 액세스 코드로 코딩 테스트 정보 조회
        CodingTest codingTest = codingTestMapper.findByAccessCode(req.getAccessCode());

        if (codingTest == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "존재하지 않는 코딩 테스트입니다.");
        }

        Long testId = codingTest.getId();

        // 2. 요청된 각 문제별 코드 업데이트 수행
        for (CodeProblem cp : req.getCodes()) {
            Long problemId = cp.getProblemId();
            String newCode = cp.getCode();

            // test_problems 테이블에서 매핑 식별자(id) 조회
            Long testProblemId = codingTestMapper.findTestProblemId(testId, problemId);

            if (testProblemId != null) {
                // 유저 ID와 매핑 식별자를 조건으로 코드 수정 실행
                codingTestMapper.updateUserTestCode(userId, testProblemId, newCode);
            }
        }
    }

    public List<CodingTestDashBoardResponse> getAllCodingTests(Long userId) {
        List<CodingTest> codingTests = codingTestMapper.findByUserId(userId);
        List<CodingTestDashBoardResponse> res = new ArrayList<>();
        for (CodingTest codingTest : codingTests) {
            String progress = "";
            if (LocalDateTime.now().isBefore(codingTest.getStartTime())) progress = "진행 전";
            else if (LocalDateTime.now().isBefore(codingTest.getStartTime().plusHours(codingTest.getExamDuration()))) progress = "진행 중";
            else progress = "종료";
            res.add(new CodingTestDashBoardResponse(codingTest.getTitle(), codingTest.getStartTime(), codingTest.getExamDuration(), progress, codingTest.getAccessCode()));
        }
        return res;
    }
}
