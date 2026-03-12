package com.dpjts.ilms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "로그인 요청 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthLoginRequestDto {

    @Schema(description = "회원 아이디", example = "user01")
    @NotBlank(message = "회원 아이디는 필수입니다")
    @Size(min = 4, max = 30, message = "회원 아이디는 4~30자까지 입력 가능합니다")
    private String memberId;

    @Schema(description = "비밀번호", example = "password1234")
    @NotBlank(message = "비밀번호는 필수입니다")
    @Size(min = 8, max = 100, message = "비밀번호는 8~100자까지 입력 가능합니다")
    private String memberPassword;
}
