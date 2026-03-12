package com.dpjts.ilms.dto;

import com.dpjts.ilms.entity.Member;
import com.dpjts.ilms.entity.MemberGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "회원 응답 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberResponseDto {

    @Schema(description = "회원 아이디 (PK)", example = "user01")
    private String memberId;

    @Schema(description = "이름", example = "홍길동")
    private String memberName;

    @Schema(description = "나이", example = "28")
    private Integer memberAge;

    @Schema(description = "성별 (M/F)", example = "M")
    private String memberGender;

    @Schema(description = "거주지", example = "서울시 강남구")
    private String memberAddress;

    @Schema(description = "회원 그룹", example = "USER")
    private MemberGroup memberGroup;

    @Schema(description = "사용여부 (0:Y, 1:N)", example = "0")
    private Integer useYn;

    @Schema(description = "등록일시", example = "2026-01-22T10:30:00")
    private LocalDateTime regDt;

    @Schema(description = "수정일시")
    private LocalDateTime updDt;

    public static MemberResponseDto fromEntity(Member member) {
        return MemberResponseDto.builder()
                .memberId(member.getMemberId())
                .memberName(member.getMemberName())
                .memberAge(member.getMemberAge())
                .memberGender(member.getMemberGender())
                .memberAddress(member.getMemberAddress())
                .memberGroup(member.getMemberGroup())
                .useYn(member.getUseYn())
                .regDt(member.getRegDt())
                .updDt(member.getUpdDt())
                .build();
    }
}
