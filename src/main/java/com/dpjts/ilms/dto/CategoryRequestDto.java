package com.dpjts.ilms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "카테고리 등록 요청 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryRequestDto {
    
    @Schema(description = "카테고리명 (필수, 중복불가)", example = "철학")
    @NotBlank(message = "카테고리명은 필수입니다")
    @Size(max = 100, message = "카테고리명은 최대 100자까지 입력 가능합니다")
    private String categoryName;
    
    @Schema(description = "카테고리 설명", example = "철학 및 사상 관련 도서")
    @Size(max = 500, message = "카테고리 설명은 최대 500자까지 입력 가능합니다")
    private String categoryDescription;
    
    @Schema(description = "등록자 (필수)", example = "김철수")
    @NotBlank(message = "등록자는 필수입니다")
    @Size(max = 100, message = "등록자는 최대 100자까지 입력 가능합니다")
    private String regPs;
}

