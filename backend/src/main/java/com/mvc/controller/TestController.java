package com.mvc.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mvc.common.Response;
import com.mvc.service.TestService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {
	
	private final TestService testService;

	@GetMapping
	public ResponseEntity<Response<?>> method() {
		String response = testService.testMethod();
		return ResponseEntity.ok().body(Response.builder().data(response).message("테스트 요청").build());
	}
}
