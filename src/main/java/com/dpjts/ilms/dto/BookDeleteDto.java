package com.dpjts.ilms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "도서 삭제 및 대여중단 요청 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDeleteDto {

    @Schema(description = "대여 중단 사유(1: 훼손, 2: 분실, 99: 기타)", example = "1")
    @NotBlank(message = "대여 중단 사유(bookSuspendedRs)는 필수입니다")
    private Integer bookSuspendedRs;
    
    @Schema(description = "대여 중단 요청자", example = "김수정")
    @NotBlank(message = "대여 중단 요청자(bookUpdPs)는 필수입니다")
    @Size(max = 100, message = "수정자는 최대 100자까지 입력 가능합니다")
    private String bookUpdPs;
}

