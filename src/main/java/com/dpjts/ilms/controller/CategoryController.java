package com.dpjts.ilms.controller;

import com.dpjts.ilms.dto.CategoryRequestDto;
import com.dpjts.ilms.dto.CategoryResponseDto;
import com.dpjts.ilms.service.CategoryService;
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

@Tag(name = "카테고리 관리", description = "도서 카테고리 CRUD API")
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryService categoryService;
    
    /**
     * 카테고리 등록 (Create)
     * POST /categories
     */
    @Operation(
        summary = "카테고리 등록", 
        description = """
            새로운 카테고리를 등록합니다.
            
            **카테고리 코드 자동생성**: C + 일련번호(4자리)
            - 예: C0001
            
            **참고**: 카테고리명은 중복될 수 없습니다.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "카테고리 등록 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 (중복된 카테고리명 또는 유효성 검증 실패)")
    })
    @PostMapping
    public ResponseEntity<Map<String, Object>> createCategory(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "등록할 카테고리 정보", 
                required = true,
                content = @Content(schema = @Schema(implementation = CategoryRequestDto.class))
            )
            @Valid @RequestBody CategoryRequestDto requestDto) {
        Map<String, Object> response = new HashMap<>();
        try {
            CategoryResponseDto category = categoryService.createCategory(requestDto);
            response.put("success", true);
            response.put("message", "카테고리가 성공적으로 등록되었습니다");
            response.put("data", category);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "카테고리 등록 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 전체 카테고리 목록 조회
     * GET /categories
     */
    @Operation(summary = "전체 카테고리 조회 (Read)", description = "등록된 모든 카테고리를 조회합니다. (사용/미사용 포함)")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCategories() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<CategoryResponseDto> categories = categoryService.getAllCategories();
            response.put("success", true);
            response.put("message", "카테고리 목록 조회 성공");
            response.put("data", categories);
            response.put("count", categories.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "카테고리 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 사용 중인 카테고리 목록 조회
     * GET /categories/active
     */
    @Operation(summary = "사용 중인 카테고리 조회 (Read)", description = "현재 사용 중인 카테고리(useYn=0)만 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActiveCategories() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<CategoryResponseDto> categories = categoryService.getActiveCategories();
            response.put("success", true);
            response.put("message", "사용 중인 카테고리 목록 조회 성공");
            response.put("data", categories);
            response.put("count", categories.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "카테고리 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 특정 카테고리 조회
     * GET /categories/{categoryCode}
     */
    @Operation(summary = "카테고리 상세 조회 (Read)", description = "카테고리 코드로 특정 카테고리를 조회합니다.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "404", description = "카테고리를 찾을 수 없음")
    })
    @GetMapping("/{categoryCode}")
    public ResponseEntity<Map<String, Object>> getCategoryByCode(
            @Parameter(description = "카테고리 코드", required = true, example = "C0001")
            @PathVariable String categoryCode) {
        Map<String, Object> response = new HashMap<>();
        try {
            CategoryResponseDto category = categoryService.getCategoryByCode(categoryCode);
            response.put("success", true);
            response.put("message", "카테고리 조회 성공");
            response.put("data", category);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "카테고리 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 카테고리 수정 (Update)
     * PUT /categories/{categoryCode}
     */
    @Operation(
        summary = "카테고리 수정 (Update)",
        description = """
            카테고리명만 수정 가능합니다.
            
            **수정 가능 항목**:
            - categoryName: 카테고리명
            
            **참고**: 카테고리명은 중복될 수 없습니다.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "수정 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 (중복된 카테고리명)"),
        @ApiResponse(responseCode = "404", description = "카테고리를 찾을 수 없음")
    })
    @PutMapping("/{categoryCode}")
    public ResponseEntity<Map<String, Object>> updateCategory(
            @Parameter(description = "카테고리 코드 (필수, 5자, 예: C0001)", required = true, example = "C0001")
            @PathVariable String categoryCode,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "수정할 카테고리 정보",
                required = true,
                content = @Content(schema = @Schema(implementation = com.dpjts.ilms.dto.CategoryUpdateDto.class))
            )
            @Valid @RequestBody com.dpjts.ilms.dto.CategoryUpdateDto updateDto) {
        Map<String, Object> response = new HashMap<>();
        try {
            // PK 검증
            if (categoryCode == null || categoryCode.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "카테고리 코드(categoryCode)는 필수입니다");
                response.put("error", "MISSING_CATEGORY_CODE");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 카테고리 코드 형식 검증 (C + 4자리 숫자 = 5자)
            if (!categoryCode.matches("^C\\d{4}$")) {
                response.put("success", false);
                response.put("message", "카테고리 코드 형식이 올바르지 않습니다. 형식: C + 일련번호(4자리) (예: C0001)");
                response.put("error", "INVALID_CATEGORY_CODE_FORMAT");
                response.put("providedCode", categoryCode);
                return ResponseEntity.badRequest().body(response);
            }
            
            CategoryResponseDto category = categoryService.updateCategory(categoryCode, updateDto.getCategoryName());
            response.put("success", true);
            response.put("message", "카테고리가 성공적으로 수정되었습니다");
            response.put("data", category);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("error", "VALIDATION_ERROR");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "카테고리 수정 중 오류가 발생했습니다: " + e.getMessage());
            response.put("error", "INTERNAL_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 카테고리 삭제 (Delete)
     * DELETE /categories/{categoryCode}
     */
    @Operation(
        summary = "카테고리 삭제 (Delete)",
        description = """
            카테고리를 삭제합니다. (논리적 삭제)
            
            **삭제 방식**: 실제 DB에서 삭제되지 않고, 사용여부(useYn)만 Y(0) → N(1)로 변경됩니다.
            
            **참고**: 
            - 삭제된 카테고리는 전체 목록 조회 시 포함되지만 useYn=1로 표시됩니다.
            - 삭제된 카테고리는 도서 등록 시 사용할 수 없습니다.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "삭제 성공"),
        @ApiResponse(responseCode = "404", description = "카테고리를 찾을 수 없음")
    })
    @DeleteMapping("/{categoryCode}")
    public ResponseEntity<Map<String, Object>> deleteCategory(
            @Parameter(description = "카테고리 코드 (필수, 5자, 예: C0001)", required = true, example = "C0001")
            @PathVariable String categoryCode) {
        Map<String, Object> response = new HashMap<>();
        try {
            // PK 검증
            if (categoryCode == null || categoryCode.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "카테고리 코드(categoryCode)는 필수입니다");
                response.put("error", "MISSING_CATEGORY_CODE");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 카테고리 코드 형식 검증
            if (!categoryCode.matches("^C\\d{4}$")) {
                response.put("success", false);
                response.put("message", "카테고리 코드 형식이 올바르지 않습니다. 형식: C + 일련번호(4자리) (예: C0001)");
                response.put("error", "INVALID_CATEGORY_CODE_FORMAT");
                response.put("providedCode", categoryCode);
                return ResponseEntity.badRequest().body(response);
            }
            
            categoryService.deleteCategory(categoryCode);
            response.put("success", true);
            response.put("message", "카테고리가 성공적으로 삭제되었습니다 (useYn: Y → N)");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("error", "NOT_FOUND");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "카테고리 삭제 중 오류가 발생했습니다: " + e.getMessage());
            response.put("error", "INTERNAL_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

