package com.dpjts.ilms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "로그인 응답 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthLoginResponseDto {

    @Schema(description = "액세스 토큰", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    @Schema(description = "토큰 타입", example = "Bearer")
    private String tokenType;

    @Schema(description = "만료 시간(ms)", example = "3600000")
    private long expiresInMs;

    @Schema(description = "회원 아이디", example = "user01")
    private String memberId;

    @Schema(description = "회원 그룹", example = "USER")
    private String memberGroup;
}
