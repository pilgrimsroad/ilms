package com.dpjts.ilms.dto;

import com.dpjts.ilms.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "카테고리 응답 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponseDto {
    
    @Schema(description = "카테고리 코드", example = "C0001")
    private String categoryCode;
    
    @Schema(description = "카테고리명", example = "소설")
    private String categoryName;
    
    @Schema(description = "카테고리 설명", example = "소설 및 문학작품 카테고리")
    private String categoryDescription;
    
    @Schema(description = "사용여부 (0:사용, 1:미사용)", example = "0")
    private Integer useYn;
    
    @Schema(description = "등록일시", example = "2026-01-22T10:30:00")
    private LocalDateTime regDt;
    
    @Schema(description = "등록자", example = "SYSTEM")
    private String regPs;
    
    public static CategoryResponseDto fromEntity(Category category) {
        return CategoryResponseDto.builder()
                .categoryCode(category.getCategoryCode())
                .categoryName(category.getCategoryName())
                .categoryDescription(category.getCategoryDescription())
                .useYn(category.getUseYn())
                .regDt(category.getRegDt())
                .regPs(category.getRegPs())
                .build();
    }
}

