package com.dpjts.ilms.service;

import com.dpjts.ilms.dto.CategoryRequestDto;
import com.dpjts.ilms.dto.CategoryResponseDto;
import com.dpjts.ilms.entity.Category;
import com.dpjts.ilms.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("카테고리 서비스 테스트")
class CategoryServiceTest {
    
    @Mock
    private CategoryRepository categoryRepository;
    
    @InjectMocks
    private CategoryService categoryService;
    
    private Category testCategory;
    
    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .categoryCode("C0001")
                .categoryName("문학")
                .categoryDescription("문학 작품 카테고리")
                .useYn(0)
                .regPs("SYSTEM")
                .build();
    }
    
    @Test
    @DisplayName("카테고리 생성 성공")
    void createCategory_Success() {
        // given
        CategoryRequestDto requestDto = CategoryRequestDto.builder()
                .categoryName("역사")
                .categoryDescription("역사 도서")
                .regPs("홍길동")
                .build();
        
        given(categoryRepository.existsByCategoryName("역사")).willReturn(false);
        given(categoryRepository.findAll()).willReturn(Arrays.asList(testCategory));
        given(categoryRepository.save(any(Category.class))).willAnswer(invocation -> {
            Category saved = invocation.getArgument(0);
            saved.setCategoryCode("C0002");
            return saved;
        });
        
        // when
        CategoryResponseDto result = categoryService.createCategory(requestDto);
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.getCategoryCode()).isEqualTo("C0002");
        assertThat(result.getCategoryName()).isEqualTo("역사");
        assertThat(result.getUseYn()).isEqualTo(0);
        
        verify(categoryRepository).existsByCategoryName("역사");
        verify(categoryRepository).save(any(Category.class));
    }
    
    @Test
    @DisplayName("카테고리 생성 실패 - 중복된 카테고리명")
    void createCategory_Fail_DuplicateName() {
        // given
        CategoryRequestDto requestDto = CategoryRequestDto.builder()
                .categoryName("문학")
                .categoryDescription("중복 테스트")
                .regPs("테스트")
                .build();
        
        given(categoryRepository.existsByCategoryName("문학")).willReturn(true);
        
        // when & then
        assertThatThrownBy(() -> categoryService.createCategory(requestDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("이미 존재하는 카테고리명입니다");
        
        verify(categoryRepository, never()).save(any(Category.class));
    }
    
    @Test
    @DisplayName("전체 카테고리 조회 성공")
    void getAllCategories_Success() {
        // given
        Category category2 = Category.builder()
                .categoryCode("C0002")
                .categoryName("경제경영")
                .useYn(0)
                .build();
        
        given(categoryRepository.findAll()).willReturn(Arrays.asList(testCategory, category2));
        
        // when
        List<CategoryResponseDto> results = categoryService.getAllCategories();
        
        // then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getCategoryName()).isEqualTo("문학");
        assertThat(results.get(1).getCategoryName()).isEqualTo("경제경영");
    }
    
    @Test
    @DisplayName("사용 중인 카테고리 조회 성공")
    void getActiveCategories_Success() {
        // given
        given(categoryRepository.findByUseYn(0)).willReturn(Arrays.asList(testCategory));
        
        // when
        List<CategoryResponseDto> results = categoryService.getActiveCategories();
        
        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCategoryCode()).isEqualTo("C0001");
        assertThat(results.get(0).getUseYn()).isEqualTo(0);
    }
    
    @Test
    @DisplayName("카테고리 코드로 조회 성공")
    void getCategoryByCode_Success() {
        // given
        given(categoryRepository.findById("C0001")).willReturn(Optional.of(testCategory));
        
        // when
        CategoryResponseDto result = categoryService.getCategoryByCode("C0001");
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.getCategoryCode()).isEqualTo("C0001");
        assertThat(result.getCategoryName()).isEqualTo("문학");
    }
    
    @Test
    @DisplayName("카테고리 조회 실패 - 존재하지 않는 코드")
    void getCategoryByCode_Fail_NotFound() {
        // given
        given(categoryRepository.findById("C9999")).willReturn(Optional.empty());
        
        // when & then
        assertThatThrownBy(() -> categoryService.getCategoryByCode("C9999"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("카테고리를 찾을 수 없습니다");
    }
    
    @Test
    @DisplayName("카테고리 수정 성공")
    void updateCategory_Success() {
        // given
        given(categoryRepository.findById("C0001")).willReturn(Optional.of(testCategory));
        given(categoryRepository.existsByCategoryName("문학(수정)")).willReturn(false);
        given(categoryRepository.save(any(Category.class))).willAnswer(invocation -> invocation.getArgument(0));
        
        // when
        CategoryResponseDto result = categoryService.updateCategory("C0001", "문학(수정)");
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.getCategoryName()).isEqualTo("문학(수정)");
        
        verify(categoryRepository).save(testCategory);
    }
    
    @Test
    @DisplayName("카테고리 수정 실패 - 중복된 카테고리명")
    void updateCategory_Fail_DuplicateName() {
        // given
        given(categoryRepository.findById("C0001")).willReturn(Optional.of(testCategory));
        given(categoryRepository.existsByCategoryName("경제경영")).willReturn(true);
        
        // when & then
        assertThatThrownBy(() -> categoryService.updateCategory("C0001", "경제경영"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("이미 존재하는 카테고리명입니다");
    }
    
    @Test
    @DisplayName("카테고리 삭제 성공 - 논리적 삭제")
    void deleteCategory_Success() {
        // given
        given(categoryRepository.findById("C0001")).willReturn(Optional.of(testCategory));
        given(categoryRepository.save(any(Category.class))).willAnswer(invocation -> invocation.getArgument(0));
        
        // when
        categoryService.deleteCategory("C0001");
        
        // then
        assertThat(testCategory.getUseYn()).isEqualTo(1);  // Y(0) → N(1)
        verify(categoryRepository).save(testCategory);
    }
    
    @Test
    @DisplayName("카테고리 삭제 실패 - 존재하지 않는 코드")
    void deleteCategory_Fail_NotFound() {
        // given
        given(categoryRepository.findById("C9999")).willReturn(Optional.empty());
        
        // when & then
        assertThatThrownBy(() -> categoryService.deleteCategory("C9999"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("카테고리를 찾을 수 없습니다");
        
        verify(categoryRepository, never()).save(any(Category.class));
    }
}


