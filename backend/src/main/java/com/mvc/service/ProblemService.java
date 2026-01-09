package com.mvc.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mvc.domain.problem.Example;
import com.mvc.domain.problem.Problem;
import com.mvc.dto.ProblemEntity;
import com.mvc.dto.RandomRequest;
import com.mvc.exception.ApiException;
import com.mvc.mapper.ProblemMapper;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class ProblemService {



    private final ProblemMapper problemMapper;
    private static final String PROBLEM_URL = "https://www.acmicpc.net/problem/";
    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                    + "AppleWebKit/537.36 (KHTML, like Gecko) "
                    + "Chrome/91.0.4472.124 Safari/537.36";

    private final RestTemplate restTemplate = new RestTemplate();

    private static final Map<String, String> TIER_RANGE = Map.of(
            "브론즈", "1..5",
            "실버", "6..10",
            "골드", "11..15",
            "플래티넘", "16..20"
    );

    private static final Map<String, String> ALGO_TAG = Map.of(
            "구현", "implementation",
            "수학", "math",
            "자료구조", "data_structures",
            "정렬", "sorting",
            "이분 탐색", "binary_search",
            "그래프탐색", "graph_traversal",
            "최단 경로", "shortest_path",
            "브루트포스", "bruteforcing",
            "그리디", "greedy",
            "다이나믹 프로그래밍", "dp"
    );

    @Transactional
    public Problem getProblem(Long id) {
        if (id == null || id <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "잘못된 문제 번호입니다. id=" + id);
        }

        // 1) 먼저 DB에서 조회 시도 (ProblemEntity 사용)
        ProblemEntity base = problemMapper.findById(id);
        if (base != null) {

            List<String> inputExamples  = problemMapper.findInputExamples(id);
            List<String> outputExamples = problemMapper.findOutputExamples(id);

            int caseCount = Math.min(inputExamples.size(), outputExamples.size());
            List<Example> examples = new ArrayList<>();

            for (int i = 0; i < caseCount; i++) {
                examples.add(
                        Example.builder()
                                .id(id)  // problem_id로 사용
                                .input_example(inputExamples.get(i))
                                .output_example(outputExamples.get(i))
                                .build()
                );
            }

            // ▶ 외부로 내보낼 때만 도메인 Problem으로 조립
            return Problem.builder()
                    .id(base.getId())
                    .timeLimit(base.getTimeLimit())
                    .memoryLimit(base.getMemoryLimit())
                    .title(base.getTitle())
                    .problemContent(base.getProblemContent())
                    .inputContent(base.getInputContent())
                    .outputContent(base.getOutputContent())
                    .limitContent(base.getLimitContent())
                    .examples(examples)
                    .build();
        }

        // 2) DB에 없으면 → 크롤링 + DB 저장
        try {
            // Jsoup로 HTML 로딩
            Document doc = Jsoup.connect(PROBLEM_URL + id)
                    .userAgent(USER_AGENT)
                    .timeout(5000)
                    .get();

            // 제목 / 본문 / 입출력 / 제한 설명 파싱
            var titleEl  = doc.selectFirst("#problem_title");
            var descEl   = doc.selectFirst("#problem_description");
            var inputEl  = doc.selectFirst("#problem_input");
            var outputEl = doc.selectFirst("#problem_output");
            var limitEl  = doc.selectFirst("#problem_limit");

            String title          = titleEl  != null ? titleEl.text()  : "";
            String problemContent = descEl   != null ? descEl.html()   : "";
            String inputContent   = inputEl  != null ? inputEl.html()  : "";
            String outputContent  = outputEl != null ? outputEl.html() : "";
            String limitContent   = limitEl  != null ? limitEl.html()  : "";

            // 시간 / 메모리 제한 파싱
            var infoTds = doc.select("table#problem-info tbody tr td");
            String timeLimit   = "";
            String memoryLimit = "";

            if (infoTds.size() >= 2) {
                timeLimit   = infoTds.get(0).text(); // 예: "1 초"
                memoryLimit = infoTds.get(1).text(); // 예: "512 MB"
            }

            // 예제 입력 / 출력 리스트 수집
            List<String> sampleInputs  = new ArrayList<>();
            List<String> sampleOutputs = new ArrayList<>();

            doc.select("pre[id^=sample-input-]")
                    .forEach(e -> sampleInputs.add(e.wholeText()));
            doc.select("pre[id^=sample-output-]")
                    .forEach(e -> sampleOutputs.add(e.wholeText()));

            // 필수 값 검증
            if (title.isEmpty() || problemContent.isEmpty()) {
                throw new ApiException(HttpStatus.NOT_FOUND, "문제를 찾을 수 없습니다. id=" + id);
            }

            // DB 저장용 ProblemEntity 생성
            ProblemEntity entity = new ProblemEntity();
            entity.setId(id);
            entity.setTimeLimit(timeLimit);
            entity.setMemoryLimit(memoryLimit);
            entity.setTitle(title);
            entity.setProblemContent(problemContent);
            entity.setInputContent(inputContent);
            entity.setOutputContent(outputContent);
            entity.setLimitContent(limitContent);

            // DB 저장
            problemMapper.insertProblem(entity);

            if (!sampleInputs.isEmpty()) {
                problemMapper.insertInputExamples(id, sampleInputs);
            }
            if (!sampleOutputs.isEmpty()) {
                problemMapper.insertOutputExamples(id, sampleOutputs);
            }

            // 응답용 Problem (예제까지 붙여서) 구성
            int caseCount = Math.min(sampleInputs.size(), sampleOutputs.size());
            List<Example> examples = new ArrayList<>();
            for (int i = 0; i < caseCount; i++) {
                examples.add(
                        Example.builder()
                                .id(id)
                                .input_example(sampleInputs.get(i))
                                .output_example(sampleOutputs.get(i))
                                .build()
                );
            }

            return Problem.builder()
                    .id(id)
                    .timeLimit(timeLimit)
                    .memoryLimit(memoryLimit)
                    .title(title)
                    .problemContent(problemContent)
                    .inputContent(inputContent)
                    .outputContent(outputContent)
                    .limitContent(limitContent)
                    .examples(examples)
                    .build();

        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "크롤링 실패: id=" + id, e);
        }
    }

    public int selectByRandom(String tier, String algo) {
        // 1. tier / algo 변환
        String tierRange = TIER_RANGE.get(tier);
        String algoTag = ALGO_TAG.get(algo);

        // 2. query 생성 (조건부)
        List<String> queryParts = new ArrayList<>();

        if (algoTag != null) {
            queryParts.add("tag:" + algoTag);
        }

        if (tierRange != null) {
            queryParts.add("tier:" + tierRange);
        } else {
            queryParts.add("tier:1..20");
        }

        String query = String.join(" ", queryParts);

        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl("https://solved.ac/api/v3/search/problem")
                .queryParam("sort", "random")
                .queryParam("page", 1)
                .queryParam("query", query);

        String url = builder.build().toUriString();

        // 3. 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json");
        headers.set("x-solvedac-language", "ko");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        System.out.println("url : " + url);

        // 4. 요청
        ResponseEntity<String> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        System.out.println("response : " + response);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(response.getBody());

            JsonNode items = root.get("items");

            if (items == null || !items.isArray() || items.isEmpty()) {
                throw new IllegalStateException("조건에 맞는 문제가 없습니다.");
            }

            // 한국어 문제만 필터링
            List<Integer> koreanProblems = new ArrayList<>();
            for (JsonNode item : items) {
                JsonNode titles = item.get("titles");
                if (titles != null && titles.isArray()) {
                    for (JsonNode title : titles) {
                        if (title.has("language") &&
                                "ko".equals(title.get("language").asText()) &&
                                title.has("isOriginal") &&
                                title.get("isOriginal").asBoolean()) {
                            koreanProblems.add(item.get("problemId").asInt());
                            break;
                        }
                    }
                }
            }

            if (koreanProblems.isEmpty()) {
                throw new IllegalStateException("조건에 맞는 한국어 문제가 없습니다.");
            }

            // 랜덤하게 하나 선택
            return koreanProblems.get(new Random().nextInt(koreanProblems.size()));

        } catch (JsonProcessingException e) {
            throw new RuntimeException("solved.ac 응답 파싱 실패", e);
        }
    }

}