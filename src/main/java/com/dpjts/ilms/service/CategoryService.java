package com.dpjts.ilms.service;

import com.dpjts.ilms.dto.CategoryRequestDto;
import com.dpjts.ilms.dto.CategoryResponseDto;
import com.dpjts.ilms.entity.Category;
import com.dpjts.ilms.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    
    @Transactional
    public CategoryResponseDto createCategory(CategoryRequestDto requestDto) {
        // 카테고리명 중복 체크
        if (categoryRepository.existsByCategoryName(requestDto.getCategoryName())) {
            throw new IllegalArgumentException("이미 존재하는 카테고리명입니다: " + requestDto.getCategoryName());
        }
        
        // 카테고리 코드 생성
        String categoryCode = generateCategoryCode();
        
        Category category = Category.builder()
                .categoryCode(categoryCode)
                .categoryName(requestDto.getCategoryName())
                .categoryDescription(requestDto.getCategoryDescription())
                .useYn(0) // 기본값: 사용(Y)
                .regPs(requestDto.getRegPs())
                .build();
        
        Category savedCategory = categoryRepository.save(category);
        return CategoryResponseDto.fromEntity(savedCategory);
    }
    
    /**
     * 카테고리 코드 생성
     * 형식: C + 일련번호(4자리)
     * 예: C0001
     */
    private String generateCategoryCode() {
        List<Category> allCategories = categoryRepository.findAll();
        
        if (allCategories.isEmpty()) {
            log.debug("카테고리 코드 생성: code=C0001 (첫 번째 카테고리)");
            return "C0001";
        }
        
        // 최대 일련번호 찾기 (순수 자바 스트림)
        int maxSequence = allCategories.stream()
                .map(Category::getCategoryCode)
                .filter(code -> code != null && code.startsWith("C") && code.length() == 5)
                .map(code -> code.substring(1)) // "C0001" → "0001"
                .mapToInt(seq -> {
                    try {
                        return Integer.parseInt(seq);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        
        int nextSequence = maxSequence + 1;
        
        // 일련번호를 4자리로 포맷팅 (앞자리 0 채움)
        String sequenceStr = String.format("%04d", nextSequence);
        
        String generatedCode = "C" + sequenceStr;
        log.debug("카테고리 코드 생성: code={}, maxSequence={}, totalCategories={}", 
                  generatedCode, maxSequence, allCategories.size());
        
        return generatedCode;
    }
    
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getActiveCategories() {
        return categoryRepository.findByUseYn(0).stream()
                .map(CategoryResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public CategoryResponseDto getCategoryByCode(String categoryCode) {
        Category category = categoryRepository.findById(categoryCode)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다: " + categoryCode));
        return CategoryResponseDto.fromEntity(category);
    }
    
    @Transactional
    public CategoryResponseDto updateCategory(String categoryCode, String categoryName) {
        Category category = categoryRepository.findById(categoryCode)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다: " + categoryCode));
        
        // 카테고리명 공백 체크
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("카테고리명은 필수입니다. 빈 값일 수 없습니다");
        }
        
        String trimmedName = categoryName.trim();
        
        // 카테고리명 중복 체크 (자기 자신 제외)
        if (!category.getCategoryName().equals(trimmedName) && 
            categoryRepository.existsByCategoryName(trimmedName)) {
            throw new IllegalArgumentException("이미 존재하는 카테고리명입니다: " + trimmedName);
        }
        
        category.setCategoryName(trimmedName);
        Category updatedCategory = categoryRepository.save(category);
        return CategoryResponseDto.fromEntity(updatedCategory);
    }
    
    @Transactional
    public void deleteCategory(String categoryCode) {
        Category category = categoryRepository.findById(categoryCode)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다: " + categoryCode));
        
        // 논리적 삭제: useYn을 1(N)로 변경
        category.setUseYn(1);
        categoryRepository.save(category);
    }
}

