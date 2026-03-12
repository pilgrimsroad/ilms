package com.dpjts.ilms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "도서 등록 요청 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRequestDto {
    
    @Schema(description = "카테고리 코드 목록 (필수, 최소 1개 이상)", example = "[\"C0001\", \"C0002\"]")
    @NotEmpty(message = "카테고리는 최소 1개 이상 선택해야 합니다")
    private List<String> categoryCodes;
    
    @Schema(description = "도서 제목 (필수)", example = "해리포터와 마법사의 돌")
    @NotBlank(message = "도서 제목은 필수입니다")
    @Size(max = 1000, message = "도서 제목은 최대 1000자까지 입력 가능합니다")
    private String bookTitle;
    
    @Schema(description = "지은이 (필수)", example = "J.K. 롤링")
    @NotBlank(message = "지은이는 필수입니다")
    @Size(max = 100, message = "지은이는 최대 100자까지 입력 가능합니다")
    private String bookAuthor;
    
    @Schema(description = "등록자 (필수)", example = "김영희")
    @NotBlank(message = "등록자는 필수입니다")
    @Size(max = 100, message = "등록자는 최대 100자까지 입력 가능합니다")
    private String bookRegPs;
}

