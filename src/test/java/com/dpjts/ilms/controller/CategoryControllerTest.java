package com.dpjts.ilms.controller;

import com.dpjts.ilms.dto.CategoryRequestDto;
import com.dpjts.ilms.dto.CategoryResponseDto;
import com.dpjts.ilms.dto.CategoryUpdateDto;
import com.dpjts.ilms.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@WebMvcTest(CategoryController.class)
@DisplayName("카테고리 컨트롤러 테스트")
class CategoryControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockitoBean
    private CategoryService categoryService;
    
    private CategoryResponseDto testCategoryResponse;
    
    @BeforeEach
    void setUp() {
        testCategoryResponse = CategoryResponseDto.builder()
                .categoryCode("C0001")
                .categoryName("문학")
                .categoryDescription("문학 작품 카테고리")
                .useYn(0)
                .regDt(LocalDateTime.now())
                .regPs("SYSTEM")
                .build();
    }
    
    @Test
    @DisplayName("카테고리 등록 성공")
    void createCategory_Success() throws Exception {
        // given
        CategoryRequestDto requestDto = CategoryRequestDto.builder()
                .categoryName("역사")
                .categoryDescription("역사 도서")
                .regPs("홍길동")
                .build();
        
        CategoryResponseDto responseDto = CategoryResponseDto.builder()
                .categoryCode("C0002")
                .categoryName("역사")
                .categoryDescription("역사 도서")
                .useYn(0)
                .regPs("홍길동")
                .build();
        
        BDDMockito.given(categoryService.createCategory(ArgumentMatchers.any(CategoryRequestDto.class))).willReturn(responseDto);
        
        // when & then
        mockMvc.perform(post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("카테고리가 성공적으로 등록되었습니다"))
                .andExpect(jsonPath("$.data.categoryCode").value("C0002"))
                .andExpect(jsonPath("$.data.categoryName").value("역사"));
    }
    
    @Test
    @DisplayName("카테고리 등록 실패 - 유효성 검증")
    void createCategory_Fail_Validation() throws Exception {
        // given - 카테고리명 누락
        CategoryRequestDto requestDto = CategoryRequestDto.builder()
                .categoryDescription("설명만 있음")
                .regPs("홍길동")
                .build();
        
        // when & then
        mockMvc.perform(post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("전체 카테고리 조회 성공")
    void getAllCategories_Success() throws Exception {
        // given
        List<CategoryResponseDto> categoryList = Arrays.asList(testCategoryResponse);
        BDDMockito.given(categoryService.getAllCategories()).willReturn(categoryList);
        
        // when & then
        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].categoryCode").value("C0001"))
                .andExpect(jsonPath("$.count").value(1));
    }
    
    @Test
    @DisplayName("사용 중인 카테고리 조회 성공")
    void getActiveCategories_Success() throws Exception {
        // given
        BDDMockito.given(categoryService.getActiveCategories()).willReturn(Arrays.asList(testCategoryResponse));
        
        // when & then
        mockMvc.perform(get("/categories/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].useYn").value(0));
    }
    
    @Test
    @DisplayName("특정 카테고리 조회 성공")
    void getCategoryByCode_Success() throws Exception {
        // given
        BDDMockito.given(categoryService.getCategoryByCode("C0001")).willReturn(testCategoryResponse);
        
        // when & then
        mockMvc.perform(get("/categories/C0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.categoryCode").value("C0001"))
                .andExpect(jsonPath("$.data.categoryName").value("문학"));
    }
    
    @Test
    @DisplayName("카테고리 조회 실패 - 존재하지 않는 코드")
    void getCategoryByCode_Fail_NotFound() throws Exception {
        // given
        BDDMockito.given(categoryService.getCategoryByCode("C9999"))
                .willThrow(new IllegalArgumentException("카테고리를 찾을 수 없습니다: C9999"));
        
        // when & then
        mockMvc.perform(get("/categories/C9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(containsString("카테고리를 찾을 수 없습니다")));
    }
    
    @Test
    @DisplayName("카테고리 수정 성공")
    void updateCategory_Success() throws Exception {
        // given
        CategoryUpdateDto updateDto = CategoryUpdateDto.builder()
                .categoryName("문학(수정)")
                .build();
        
        CategoryResponseDto updatedResponse = CategoryResponseDto.builder()
                .categoryCode("C0001")
                .categoryName("문학(수정)")
                .useYn(0)
                .build();
        
        BDDMockito.given(categoryService.updateCategory("C0001", "문학(수정)")).willReturn(updatedResponse);
        
        // when & then
        mockMvc.perform(put("/categories/C0001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.categoryName").value("문학(수정)"));
    }
    
    @Test
    @DisplayName("카테고리 삭제 성공")
    void deleteCategory_Success() throws Exception {
        // given
        BDDMockito.willDoNothing().given(categoryService).deleteCategory("C0001");
        
        // when & then
        mockMvc.perform(delete("/categories/C0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value(containsString("성공적으로 삭제되었습니다")));
        
        verify(categoryService).deleteCategory("C0001");
    }
    
    @Test
    @DisplayName("카테고리 삭제 실패 - 존재하지 않는 코드")
    void deleteCategory_Fail_NotFound() throws Exception {
        // given
        BDDMockito.willThrow(new IllegalArgumentException("카테고리를 찾을 수 없습니다: C9999"))
                .given(categoryService).deleteCategory("C9999");
        
        // when & then
        mockMvc.perform(delete("/categories/C9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}

