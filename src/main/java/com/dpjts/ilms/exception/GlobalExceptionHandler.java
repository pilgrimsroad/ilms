package com.dpjts.ilms.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 전역 예외 처리 핸들러
 * 
 * <p>모든 Controller에서 발생하는 예외를 중앙에서 처리하여
 * 일관된 에러 응답 형식을 제공하고, 민감한 정보 노출을 방지합니다.</p>
 * 
 * @author taskforce
 * @since 1.0
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * 비즈니스 로직 검증 실패 (IllegalArgumentException)
     * 예: 존재하지 않는 카테고리, 중복된 이름 등
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("Validation error: {}", e.getMessage());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "VALIDATION_ERROR");
        response.put("message", e.getMessage());  // 우리가 정의한 메시지만 노출
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.badRequest().body(response);
    }
    
    /**
     * 입력값 검증 실패 (Validation)
     * 예: @NotBlank, @Size 등의 검증 실패
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationError(MethodArgumentNotValidException e) {
        log.warn("Input validation failed: {}", e.getBindingResult());
        
        // 모든 검증 실패 필드 수집
        String errorMessage = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "INVALID_INPUT");
        response.put("message", errorMessage);
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.badRequest().body(response);
    }
    
    /**
     * 데이터베이스 무결성 위반 (DataIntegrityViolationException)
     * 예: 유니크 제약 위반, FK 제약 위반 등
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        // 로그에는 상세 에러 기록 (개발자용)
        log.error("Data integrity violation occurred", e);
        
        // 사용자에게는 일반화된 메시지만 (상세 정보 숨김)
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "DUPLICATE_ERROR");
        response.put("message", "중복된 데이터이거나 데이터 제약 조건을 위반했습니다");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.badRequest().body(response);
    }
    
    /**
     * 예상치 못한 모든 예외 처리
     * 내부 구조 정보를 숨기고 일반적인 메시지만 반환
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception e) {
        // 로그에는 전체 스택 트레이스 기록 (개발자/관리자용)
        log.error("Unexpected error occurred: {}", e.getMessage(), e);
        
        // 사용자에게는 상세 정보를 숨기고 일반적인 메시지만 제공
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "INTERNAL_ERROR");
        response.put("message", "일시적인 오류가 발생했습니다. 잠시 후 다시 시도해주세요");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
