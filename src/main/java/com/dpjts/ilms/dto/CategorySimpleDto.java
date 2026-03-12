package com.dpjts.ilms.dto;

import com.dpjts.ilms.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "카테고리 간단 정보 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorySimpleDto {
    
    @Schema(description = "카테고리 코드", example = "C0001")
    private String categoryCode;
    
    @Schema(description = "카테고리명", example = "문학")
    private String categoryName;
    
    public static CategorySimpleDto fromEntity(Category category) {
        return CategorySimpleDto.builder()
                .categoryCode(category.getCategoryCode())
                .categoryName(category.getCategoryName())
                .build();
    }
}


