package com.mvc.controller;

import com.mvc.common.Response;
import com.mvc.domain.codingtest.CodingTest;
import com.mvc.dto.CodingTestCodeUpdateRequest;
import com.mvc.dto.CodingTestCreateRequest;
import com.mvc.dto.CodingTestDashBoardResponse;
import com.mvc.dto.CodingTestResponse;
import com.mvc.service.CodingTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/codingtest")
public class CodingTestController {

    private final CodingTestService codingTestService;

    @PostMapping
    public ResponseEntity<Response<String>> createCodingTest(@RequestBody CodingTestCreateRequest req) {

        CodingTest test = codingTestService.createCodingTest(req);
        codingTestService.setTestProblem(test, req);

        URI location = URI.create("/codingtest/" + test.getAccessCode());

        // 3. 201 Created 응답 반환
        return ResponseEntity.created(location).body(
                Response.<String>builder()
                        .data(test.getAccessCode())
                        .message("코딩 테스트 생성 완료")
                        .build()
        );
    }

    @GetMapping("/{accessCode}")
    public ResponseEntity<Response<CodingTestResponse>> getCodingTest(@PathVariable String accessCode, @AuthenticationPrincipal Long userId) {
        CodingTestResponse res = codingTestService.getCodingTest(accessCode, userId);

        System.out.println(res);

        return ResponseEntity.ok().body(
                Response.<CodingTestResponse>builder()
                        .data(res)
                        .message("코딩 테스트 입장")
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<Response<?>> getAllCodingTests(@AuthenticationPrincipal Long userId) {
        List<CodingTestDashBoardResponse> res = codingTestService.getAllCodingTests(userId);
        return ResponseEntity.ok().body(
                Response.builder()
                        .data(res)
                        .message("코테 이력 조회")
                        .build()
        );
    }

    @PatchMapping
    public ResponseEntity<Response<Void>> updateCodingTestCodes(@AuthenticationPrincipal Long userId, @RequestBody CodingTestCodeUpdateRequest req) {
        codingTestService.updateCodingTestCodes(userId, req);
        return ResponseEntity.ok().body(
                Response.<Void>builder()
                        .message("코테 코드 수정")
                        .build()
        );
    }

}
