package com.dpjts.ilms.controller;

import com.dpjts.ilms.dto.BookDeleteDto;
import com.dpjts.ilms.dto.BookRequestDto;
import com.dpjts.ilms.dto.BookResponseDto;
import com.dpjts.ilms.dto.BookUpdateDto;
import com.dpjts.ilms.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "도서 관리", description = "도서 CRUD API")
@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    
    private final BookService bookService;
    
    /**
     * 도서 등록 (Create)
     * POST /books
     */
    @Operation(
        summary = "도서 등록 (Create)", 
        description = """
            새로운 도서를 등록합니다.
            
            **도서코드 자동생성**: B + 년도(4자리) + 일련번호(7자리)
            - 예: B20260000001 (2026년 첫 번째 도서)
            - 연간 최대 9,999,999권 등록 가능
            
            **필수 입력 항목**:
            - categoryCode: 카테고리 코드 (사용 중인 카테고리만 가능)
            - bookTitle: 도서 제목
            - bookAuthor: 지은이
            - bookRegPs: 등록자
            
            **자동 설정 항목**:
            - bookCode: 자동 생성
            - bookStatus: 0 (등록)
            - useYn: 0 (사용)
            - bookRegDt: 시스템 현재시간
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "도서 등록 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 (존재하지 않는 카테고리 또는 유효성 검증 실패)")
    })
    @PostMapping
    public ResponseEntity<Map<String, Object>> createBook(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "등록할 도서 정보", 
                required = true,
                content = @Content(schema = @Schema(implementation = BookRequestDto.class))
            )
            @Valid @RequestBody BookRequestDto requestDto) {
        Map<String, Object> response = new HashMap<>();
        try {
            BookResponseDto book = bookService.createBook(requestDto);
            response.put("success", true);
            response.put("message", "도서가 성공적으로 등록되었습니다");
            response.put("data", book);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "도서 등록 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 전체 도서 목록 조회
     * GET /books
     */
    @Operation(summary = "전체 도서 조회 (Read)", description = "등록된 모든 도서를 조회합니다. 카테고리 정보와 상태값이 포함됩니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllBooks() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BookResponseDto> books = bookService.getAllBooks();
            response.put("success", true);
            response.put("message", "도서 목록 조회 성공");
            response.put("data", books);
            response.put("count", books.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "도서 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 도서 검색
     * GET /books/search
     */
    @Operation(
        summary = "도서 검색 (Read)",
        description = """
            도서를 검색합니다. 여러 조건을 조합하여 검색할 수 있습니다.
            
            **검색 조건** (선택, 하나 이상 필수):
            - categoryName: 카테고리명 (부분 일치)
            - bookTitle: 도서 제목 (부분 일치)
            - bookAuthor: 지은이 (부분 일치)
            
            **검색 예시**:
            - 제목 검색: ?bookTitle=코스모스
            - 저자 검색: ?bookAuthor=권태영
            - 카테고리 검색: ?categoryName=문학
            - 복합 검색: ?categoryName=IT&bookTitle=데이터
            
            **참고**: 
            - 모든 검색은 부분 일치로 동작합니다.
            - 조건을 입력하지 않으면 전체 도서가 조회됩니다.
            """
    )
    @ApiResponse(responseCode = "200", description = "검색 성공")
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchBooks(
            @Parameter(description = "카테고리명 (부분 검색)", example = "문학")
            @RequestParam(required = false) String categoryName,
            @Parameter(description = "도서 제목 (부분 검색)", example = "사랑")
            @RequestParam(required = false) String bookTitle,
            @Parameter(description = "지은이 (부분 검색)", example = "권태영")
            @RequestParam(required = false) String bookAuthor) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BookResponseDto> books = bookService.searchBooks(categoryName, bookTitle, bookAuthor);
            response.put("success", true);
            response.put("message", "도서 검색 성공");
            response.put("data", books);
            response.put("count", books.size());
            
            // 검색 조건 정보 추가
            Map<String, String> searchConditions = new HashMap<>();
            if (categoryName != null && !categoryName.isEmpty()) {
                searchConditions.put("categoryName", categoryName);
            }
            if (bookTitle != null && !bookTitle.isEmpty()) {
                searchConditions.put("bookTitle", bookTitle);
            }
            if (bookAuthor != null && !bookAuthor.isEmpty()) {
                searchConditions.put("bookAuthor", bookAuthor);
            }
            response.put("searchConditions", searchConditions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "도서 검색 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 도서 수정 (Update)
     * PUT /books/{bookCode}
     */
    @Operation(
        summary = "도서 수정 (Update)",
        description = """
            도서 정보를 수정합니다.
            
            **수정 가능 항목** (하나 이상 필수):
            - categoryCodes: 카테고리 코드 목록
            - bookTitle: 도서 제목
            - bookAuthor: 지은이
            - bookStatus: 대여상태 (0:등록, 1:대여가능, 2:대여중, 3:중단, 99:기타)
            - useYn: 사용여부 변경 (0: Y, 1: N), 삭제취소 기능으로 주로 사용.
            
            **필수 항목**:
            - bookUpdPs: 수정자
            
            **자동 설정**:
            - bookUpdDt: 시스템 현재시간
            
            **주의사항**:
            - 최소 1개 이상의 수정 항목이 있어야 합니다
            - JSON에 파라미터가 있는데 값이 빈 문자열이면 에러 발생
            - 파라미터를 보내지 않으면 기존 값 유지
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "수정 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청"),
        @ApiResponse(responseCode = "404", description = "도서를 찾을 수 없음")
    })
    @PutMapping("/{bookCode}")
    public ResponseEntity<Map<String, Object>> updateBook(
            @Parameter(description = "도서코드 (필수, 12자, 예: B20260000001)", required = true, example = "B20260000001")
            @PathVariable String bookCode,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "수정할 도서 정보",
                required = true,
                content = @Content(schema = @Schema(implementation = BookUpdateDto.class))
            )
            @Valid @RequestBody BookUpdateDto updateDto) {
        Map<String, Object> response = new HashMap<>();
        try {
            // PK 검증
            if (bookCode == null || bookCode.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "도서코드(bookCode)는 필수입니다");
                response.put("error", "MISSING_BOOK_CODE");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 도서코드 형식 검증 (B + 년도 4자리 + 일련번호 7자리 = 12자)
            if (!bookCode.matches("^B\\d{11}$")) {
                response.put("success", false);
                response.put("message", "도서코드 형식이 올바르지 않습니다. 형식: B + 년도(4자리) + 일련번호(7자리) (예: B20260000001)");
                response.put("error", "INVALID_BOOK_CODE_FORMAT");
                response.put("providedCode", bookCode);
                return ResponseEntity.badRequest().body(response);
            }
            
            BookResponseDto book = bookService.updateBook(
                bookCode,
                updateDto.getCategoryCodes(),
                updateDto.getBookTitle(),
                updateDto.getBookAuthor(),
                updateDto.getBookStatus(),
                updateDto.getUseYn(),
                updateDto.getBookUpdPs()
            );
            response.put("success", true);
            response.put("message", "도서가 성공적으로 수정되었습니다");
            response.put("data", book);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("error", "VALIDATION_ERROR");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "도서 수정 중 오류가 발생했습니다: " + e.getMessage());
            response.put("error", "INTERNAL_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 도서 삭제 (Delete)
     * DELETE /books/{bookCode}
     */
    @Operation(
        summary = "도서 삭제 (Delete)",
        description = """
            도서를 삭제합니다. (논리적 삭제)
            
            **삭제 방식**: 실제 DB에서 삭제되지 않고 사용여부(useYn) 변경: Y(0) → N(1), 책 상태(bookStatus) 변경: Any → 3 으로 적용됩니다.
            
            **참고**: 
            1) 삭제된 도서는 전체 목록 조회 시 포함되지만 useYn=1로 표시됩니다.
            2) 중단사유, 수정자는 필수 입력 사항입니다.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "삭제 성공"),
        @ApiResponse(responseCode = "404", description = "도서를 찾을 수 없음")
    })
    @DeleteMapping("/{bookCode}")
    public ResponseEntity<Map<String, Object>> deleteBook(
            @Parameter(description = "도서코드 (필수, 12자, 예: B20260000001)", required = true, example = "B20260000001")
            @PathVariable String bookCode,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "삭제할 도서 정보",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BookDeleteDto.class))
            )
            @Valid @RequestBody BookDeleteDto deleteDto
    ) {
        Map<String, Object> response = new HashMap<>();
        try {
            // PK 검증
            if (bookCode == null || bookCode.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "도서코드(bookCode)는 필수입니다");
                response.put("error", "MISSING_BOOK_CODE");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 도서코드 형식 검증
            if (!bookCode.matches("^B\\d{11}$")) {
                response.put("success", false);
                response.put("message", "도서코드 형식이 올바르지 않습니다. 형식: B + 년도(4자리) + 일련번호(7자리) (예: B20260000001)");
                response.put("error", "INVALID_BOOK_CODE_FORMAT");
                response.put("providedCode", bookCode);
                return ResponseEntity.badRequest().body(response);
            }

            bookService.deleteBook(
                    bookCode,
                    deleteDto.getBookSuspendedRs(),
                    deleteDto.getBookUpdPs()
            );
            response.put("success", true);
            response.put("message", "도서코드 ["+bookCode+"]가 정상적으로 사용중단이 되었습니다.");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("error", "NOT_FOUND");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "도서 삭제 중 오류가 발생했습니다: " + e.getMessage());
            response.put("error", "INTERNAL_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

