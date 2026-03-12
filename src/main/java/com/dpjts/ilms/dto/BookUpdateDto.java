package com.dpjts.ilms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "도서 수정 요청 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookUpdateDto {
    
    @Schema(description = "카테고리 코드 목록 (변경할 경우)", example = "[\"C0001\", \"C0002\"]")
    private List<String> categoryCodes;
    
    @Schema(description = "도서 제목 (변경할 경우)", example = "수정된 도서 제목")
    @Size(max = 1000, message = "도서 제목은 최대 1000자까지 입력 가능합니다")
    private String bookTitle;
    
    @Schema(description = "지은이 (변경할 경우)", example = "수정된 저자")
    @Size(max = 100, message = "지은이는 최대 100자까지 입력 가능합니다")
    private String bookAuthor;
    
    @Schema(description = "대여상태 (변경할 경우, 0:등록, 1:대여가능, 2:대여중, 3:중단, 99:기타)", example = "1")
    private Integer bookStatus;

    @Schema(description = "사용여부 (변경할 경우, 0:Y, 1:N)", example = "0")
    private Integer useYn;
    
    @Schema(description = "수정자 (필수)", example = "김수정")
    @NotBlank(message = "수정자(bookUpdPs)는 필수입니다")
    @Size(max = 100, message = "수정자는 최대 100자까지 입력 가능합니다")
    private String bookUpdPs;
}

