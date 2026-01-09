package com.mvc.controller;

import com.mvc.common.Response;
import com.mvc.domain.notice.Notice;
import com.mvc.dto.NoticeResponse;
import com.mvc.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notice")
@RequiredArgsConstructor
public class NoticeController {
    private final NoticeService noticeService;

    // 공지사항/도움말 목록 조회
    @GetMapping
    public ResponseEntity<Response<?>> getNotice(@RequestParam String type) {
        NoticeResponse notices = noticeService.getNotice(type);
        return ResponseEntity.ok().body(
                Response.builder()
                        .data(notices)
                        .message("공지사항 / 도움말 조회")
                        .build());
    }

    // 작성 및 수정 (userId를 서비스로 전달)
    @PostMapping
    public ResponseEntity<Response<Void>> save(@AuthenticationPrincipal Long userId, @RequestBody Notice notice) {
        noticeService.saveNotice(userId, notice);
        return ResponseEntity.ok().body(
                Response.<Void>builder()
                        .message("공지사항 / 도움말 작성")
                        .build());
    }
}