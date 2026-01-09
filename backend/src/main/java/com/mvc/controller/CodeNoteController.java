package com.mvc.controller;

import com.mvc.common.Response;
import com.mvc.dto.CodeNoteDashBoardResponse;
import com.mvc.dto.CodeNoteResponse;
import com.mvc.dto.CodeNoteUpdateRequest;
import com.mvc.service.CodeNoteService;
import com.security.jwt.AccessTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/codenote")
public class CodeNoteController {

    private final CodeNoteService codeNoteService;
    private final AccessTokenProvider provider;

    @PostMapping("/{problemId}")
    public ResponseEntity<Response<Void>> createCodeNote(@PathVariable Long problemId, @AuthenticationPrincipal Long userId) {
        codeNoteService.createCodeNote(problemId, userId);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/codenote/{id}")
                .buildAndExpand(problemId)
                .toUri();
        return ResponseEntity.created(location).body(
                Response.<Void>builder()
                        .message("코드노트 생성 성공")
                        .build()
        );
    }

    @GetMapping("/{problemId}")
    public ResponseEntity<Response<CodeNoteResponse>> getCodeNote(@PathVariable Long problemId, @AuthenticationPrincipal Long userId) {
        CodeNoteResponse response = codeNoteService.getCodeNote(problemId, userId);
        return ResponseEntity.ok().body(
                Response.<CodeNoteResponse>builder()
                        .data(response)
                        .message(problemId + " 번 문제에 대한 코드노트 조회")
                        .build()
        );
    }
    
    @PutMapping("/{problemId}")
    public ResponseEntity<Response<CodeNoteResponse>> updateCodeNote(@PathVariable Long problemId, @AuthenticationPrincipal Long userId,
                                                                     @RequestBody CodeNoteUpdateRequest request) {
        CodeNoteResponse response = codeNoteService.updateCodeNote(problemId, userId, request);
        return ResponseEntity.ok().body(
                Response.<CodeNoteResponse>builder()
                        .data(response)
                        .message(problemId + " 번 문제에 대한 코드노트 수정")
                        .build()
        );
    }

    @DeleteMapping("/{problemId}")
    public ResponseEntity<Response<Void>> deleteCodeNote(@PathVariable Long problemId, @AuthenticationPrincipal Long userId) {
        codeNoteService.deleteCodeNote(problemId, userId);
        return ResponseEntity.ok().body(
                Response.<Void>builder()
                        .message(problemId + " 번 문제에 대한 코드노트 삭제")
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<Response<?>> getAllCodeNotes(@AuthenticationPrincipal Long userId) {
        List<CodeNoteDashBoardResponse> list = codeNoteService.getAllCodeNotes(userId);
        return ResponseEntity.ok().body(
                Response.builder()
                        .data(list)
                        .message("전체 코드노트 조회")
                        .build()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<Response<?>> getCodeNotesByKeyword(@AuthenticationPrincipal Long userId, @RequestParam String keyword) {
        List<CodeNoteDashBoardResponse> list = codeNoteService.getCodeNotesByKeyword(userId, keyword);
        return ResponseEntity.ok().body(
                Response.builder()
                        .data(list)
                        .message("검색어 기반 코드노트 조회")
                        .build()
        );
    }
}
