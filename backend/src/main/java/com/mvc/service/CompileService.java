package com.mvc.service;

import java.nio.charset.StandardCharsets;
import java.util.*;

import org.springframework.http.*;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class CompileService {

    private static final String PISTON_URL = "https://emkc.org/api/v2/piston/execute";

    public String compile(String code, String stdin) {

        System.out.println("code : " + code);
        System.out.println("stdin : " + stdin);

        // Body 구성
        Map<String, Object> body = new HashMap<>();
        body.put("language", "java");
        body.put("version", "15.0.2");

        // files 배열
        Map<String, String> file = new HashMap<>();
        file.put("name", "Main.java");
        file.put("content", code);

        body.put("files", Collections.singletonList(file));
        body.put("stdin", stdin);

        // HTTP 헤더
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAcceptCharset(Collections.singletonList(StandardCharsets.UTF_8));

        // 요청 객체
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        // 요청 보내기
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters()
            .add(0, new StringHttpMessageConverter(StandardCharsets.UTF_8));

        ResponseEntity<Map> response = restTemplate.exchange(
            PISTON_URL,
            HttpMethod.POST,
            request,
            Map.class
        );

        // 응답 파싱
        Map<String, Object> resp = response.getBody();
        if (resp == null) return "No Response";

        Map<String, Object> run = (Map<String, Object>) resp.get("run");
        if (run == null) return "No Run Result";

        String stdout = (String) run.get("stdout");
        String stderr = (String) run.get("stderr");

        System.out.println("run : " + run);

        if (stderr != null && !stderr.isEmpty()) {
            return "Error:\n" + stderr;
        }

        return stdout != null ? stdout : "";
    }
}
