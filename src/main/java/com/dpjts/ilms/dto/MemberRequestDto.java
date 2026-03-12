package com.dpjts.ilms.dto;

import com.dpjts.ilms.entity.MemberGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "회원 등록 요청 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberRequestDto {

    @Schema(description = "회원 아이디 (PK)", example = "user01")
    @NotBlank(message = "회원 아이디는 필수입니다")
    @Size(min = 4, max = 30, message = "회원 아이디는 4~30자까지 입력 가능합니다")
    private String memberId;

    @Schema(description = "비밀번호 (필수)", example = "password1234")
    @NotBlank(message = "비밀번호는 필수입니다")
    @Size(min = 8, max = 100, message = "비밀번호는 8~100자까지 입력 가능합니다")
    private String memberPassword;

    @Schema(description = "이름 (필수)", example = "홍길동")
    @NotBlank(message = "이름은 필수입니다")
    @Size(max = 100, message = "이름은 최대 100자까지 입력 가능합니다")
    private String memberName;

    @Schema(description = "나이 (필수)", example = "28")
    @NotNull(message = "나이는 필수입니다")
    @Min(value = 0, message = "나이는 0 이상이어야 합니다")
    @Max(value = 150, message = "나이는 150 이하이어야 합니다")
    private Integer memberAge;

    @Schema(description = "성별 (필수, M/F)", example = "M")
    @NotBlank(message = "성별은 필수입니다")
    @Pattern(regexp = "^(M|F)$", message = "성별은 M 또는 F만 입력 가능합니다")
    private String memberGender;

    @Schema(description = "거주지 (필수)", example = "서울시 강남구")
    @NotBlank(message = "거주지는 필수입니다")
    @Size(max = 200, message = "거주지는 최대 200자까지 입력 가능합니다")
    private String memberAddress;

    @Schema(description = "회원 그룹 (필수, ADMIN/USER)", example = "USER")
    @NotNull(message = "회원 그룹은 필수입니다")
    private MemberGroup memberGroup;
}
