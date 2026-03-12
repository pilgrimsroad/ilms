package com.dpjts.ilms.dto;

import com.dpjts.ilms.entity.MemberGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "회원 수정 요청 DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberUpdateDto {

    @Schema(description = "비밀번호 (변경할 경우)", example = "newPassword1234")
    @Size(min = 8, max = 100, message = "비밀번호는 8~100자까지 입력 가능합니다")
    private String memberPassword;

    @Schema(description = "이름 (변경할 경우)", example = "김철수")
    @Size(max = 100, message = "이름은 최대 100자까지 입력 가능합니다")
    private String memberName;

    @Schema(description = "나이 (변경할 경우)", example = "30")
    @Min(value = 0, message = "나이는 0 이상이어야 합니다")
    @Max(value = 150, message = "나이는 150 이하이어야 합니다")
    private Integer memberAge;

    @Schema(description = "성별 (변경할 경우, M/F)", example = "F")
    @Pattern(regexp = "^(M|F)$", message = "성별은 M 또는 F만 입력 가능합니다")
    private String memberGender;

    @Schema(description = "거주지 (변경할 경우)", example = "부산시 해운대구")
    @Size(max = 200, message = "거주지는 최대 200자까지 입력 가능합니다")
    private String memberAddress;

    @Schema(description = "회원 그룹 (변경할 경우, ADMIN/USER)", example = "ADMIN")
    private MemberGroup memberGroup;

    @Schema(description = "사용여부 (변경할 경우, 0:Y, 1:N)", example = "0")
    private Integer useYn;
}
