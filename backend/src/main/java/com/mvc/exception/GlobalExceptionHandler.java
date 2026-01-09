package com.mvc.exception;

import com.mvc.common.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Response<Void>> handleApiException(ApiException e) {
        return ResponseEntity.status(e.getStatus())
                .body(Response.<Void>builder()
                        .message(e.getMessage())
                        .build());
    }

    // type error로 service가 실행되지 못했을 때
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Response<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Response.<Void>builder()
                        .message("요청 값 형식이 올바르지 않습니다.")
                        .build());
    }

    // 마지막 안전망 (예상 못한 예외)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response<Void>> handleOther(Exception e) {
        // TODO: 로그 추가해도 괜찮을 듯
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Response.<Void>builder()
                        .message("서버 오류가 발생했습니다.")
                        .build());
    }
}