package com.dpjts.ilms.dto;

import com.dpjts.ilms.entity.Book;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Schema(description = "도서 응답 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponseDto {
    
    @Schema(description = "도서코드 (PK)", example = "B20260000001")
    private String bookCode;
    
    @Schema(description = "카테고리 목록")
    private List<CategorySimpleDto> categories;
    
    @Schema(description = "도서 제목", example = "어린 왕자")
    private String bookTitle;
    
    @Schema(description = "지은이", example = "생텍쥐페리")
    private String bookAuthor;
    
    @Schema(description = "대여상태 (0:등록, 1:대여가능, 2:대여중, 3:중단, 99:기타)", example = "0")
    private Integer bookStatus;
    
    @Schema(description = "대여상태명", example = "등록")
    private String bookStatusName;
    
    @Schema(description = "사용여부 (0:Y, 1:N)", example = "0")
    private Integer useYn;
    
    @Schema(description = "등록일시", example = "2026-01-22T10:30:00")
    private LocalDateTime bookRegDt;
    
    @Schema(description = "등록자", example = "SYSTEM")
    private String bookRegPs;
    
    @Schema(description = "중단일시")
    private LocalDateTime bookSuspendedDt;
    
    @Schema(description = "중단사유 (1:훼손, 2:분실, 99:기타)")
    private Integer bookSuspendedRs;
    
    @Schema(description = "중단사유명")
    private String bookSuspendedRsName;
    
    @Schema(description = "대여일시")
    private LocalDateTime bookRentalStartDt;
    
    @Schema(description = "반납일시")
    private LocalDateTime bookRentalEndDt;
    
    @Schema(description = "수정일시")
    private LocalDateTime bookUpdDt;
    
    @Schema(description = "수정자")
    private String bookUpdPs;
    
    public static BookResponseDto fromEntity(Book book) {
        List<CategorySimpleDto> categories = book.getCategories().stream()
                .map(CategorySimpleDto::fromEntity)
                .sorted((c1, c2) -> c1.getCategoryCode().compareTo(c2.getCategoryCode()))
                .collect(Collectors.toList());
        
        return BookResponseDto.builder()
                .bookCode(book.getBookCode())
                .categories(categories)
                .bookTitle(book.getBookTitle())
                .bookAuthor(book.getBookAuthor())
                .bookStatus(book.getBookStatus())
                .bookStatusName(getStatusName(book.getBookStatus()))
                .useYn(book.getUseYn())
                .bookRegDt(book.getBookRegDt())
                .bookRegPs(book.getBookRegPs())
                .bookSuspendedDt(book.getBookSuspendedDt())
                .bookSuspendedRs(book.getBookSuspendedRs())
                .bookSuspendedRsName(getSuspendedReasonName(book.getBookSuspendedRs()))
                .bookRentalStartDt(book.getBookRentalStartDt())
                .bookRentalEndDt(book.getBookRentalEndDt())
                .bookUpdDt(book.getBookUpdDt())
                .bookUpdPs(book.getBookUpdPs())
                .build();
    }
    
    private static String getStatusName(Integer status) {
        if (status == null) return null;
        return switch (status) {
            case 0 -> "등록";
            case 1 -> "대여가능";
            case 2 -> "대여중";
            case 3 -> "중단";
            case 99 -> "기타";
            default -> "알 수 없음";
        };
    }
    
    private static String getSuspendedReasonName(Integer reason) {
        if (reason == null) return null;
        return switch (reason) {
            case 1 -> "훼손";
            case 2 -> "분실";
            case 99 -> "기타";
            default -> "알 수 없음";
        };
    }
}

