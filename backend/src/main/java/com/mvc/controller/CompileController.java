package com.mvc.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mvc.common.Response;
import com.mvc.dto.CompileRequest;
import com.mvc.service.CompileService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/compile")
public class CompileController {

	private final CompileService compileService;
	
	@PostMapping
	public ResponseEntity<Response<String>> compile(@RequestBody CompileRequest request) {
		
	    String result = compileService.compile(request.getCode(), request.getStdin());

	    return ResponseEntity.ok().body(
                Response.<String>builder()
                        .data(result)
                        .message("테스트 요청")
                        .build());
	}
}
