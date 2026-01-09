package com.mvc.controller;

import com.mvc.common.Response;
import com.mvc.domain.problem.Problem;
import com.mvc.dto.RandomRequest;
import com.mvc.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mvc.service.ProblemService;

import lombok.RequiredArgsConstructor;

// 문제 관련 요청을 처리하는 Controller
// 문제 크롤링 및 문제 선택을 처리하는 엔드포인트 관리
@RestController
@RequestMapping("/problem")
@RequiredArgsConstructor //final 필드를 찾아서 자동 주입까지
public class ProblemController {

    private final ProblemService pService;

    // 문제 번호를 입력받아 크롤링하고 DB에 저장합니다.
    @GetMapping("/{id}")
    public ResponseEntity<Response<Problem>> getProblem(@PathVariable Long id) {
        Problem p = pService.getProblem(id);

        return ResponseEntity.ok(
                Response.<Problem>builder()
                        .message("문제 로딩 완료")
                        .data(p)
                        .build()
        );
    }

    // 난이도의 범위와 알고리즘 분류를 기반으로 무작위 문제를 선택합니다. 필요 시 크롤링하여 문제 생성 API를 호출합니다.
    @GetMapping("/random")
    public ResponseEntity<Response<Integer>> selectByRandom(@RequestParam String tier, @RequestParam String algo) {
        int problemNumber = pService.selectByRandom(tier, algo);
        return ResponseEntity.ok().body(Response.<Integer>builder().data(problemNumber).message("랜덤 문제 요청").build());
    }
}