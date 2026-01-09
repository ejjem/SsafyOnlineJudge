package com.mvc.service;

import org.springframework.stereotype.Service;

import com.mvc.mapper.TestMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TestService {

	private final TestMapper testMapper;
	
	public String testMethod() {
		return "test";
	}
	
}
