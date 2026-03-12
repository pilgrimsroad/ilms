package com.dpjts.ilms.controller;

import com.dpjts.ilms.dto.MemberRequestDto;
import com.dpjts.ilms.dto.MemberResponseDto;
import com.dpjts.ilms.dto.MemberUpdateDto;
import com.dpjts.ilms.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "회원 관리", description = "회원 CRUD API")
@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @Operation(
            summary = "회원 등록 (Create)",
            description = """
                신규 회원을 등록합니다.
                
                **필수 입력 항목**:
                - memberId: 회원 아이디 (PK)
                - memberPassword: 비밀번호
                - memberName: 이름
                - memberAge: 나이
                - memberGender: 성별 (M/F)
                - memberAddress: 거주지
                - memberGroup: 회원 그룹 (ADMIN/USER)
                
                **자동 설정 항목**:
                - useYn: 0 (사용)
                - regDt: 시스템 현재시간
                """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "회원 등록 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 (중복 아이디 또는 유효성 검증 실패)")
    })
    @PostMapping
    public ResponseEntity<Map<String, Object>> createMember(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "등록할 회원 정보",
                    required = true,
                    content = @Content(schema = @Schema(implementation = MemberRequestDto.class))
            )
            @Valid @RequestBody MemberRequestDto requestDto) {
        Map<String, Object> response = new HashMap<>();
        try {
            MemberResponseDto member = memberService.createMember(requestDto);
            response.put("success", true);
            response.put("message", "회원이 성공적으로 등록되었습니다");
            response.put("data", member);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "회원 등록 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "회원 목록 조회 (Read)", description = "등록된 모든 회원을 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllMembers() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<MemberResponseDto> members = memberService.getAllMembers();
            response.put("success", true);
            response.put("message", "회원 목록 조회 성공");
            response.put("data", members);
            response.put("count", members.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "회원 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "회원 상세 조회 (Read)", description = "회원 아이디로 특정 회원을 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없음")
    })
    @GetMapping("/{memberId}")
    public ResponseEntity<Map<String, Object>> getMemberById(
            @Parameter(description = "회원 아이디", required = true, example = "user01")
            @PathVariable String memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            MemberResponseDto member = memberService.getMemberById(memberId);
            response.put("success", true);
            response.put("message", "회원 조회 성공");
            response.put("data", member);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "회원 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(
            summary = "회원 수정 (Update)",
            description = """
                회원 정보를 수정합니다.
                
                **수정 가능 항목** (하나 이상 필수):
                - memberPassword: 비밀번호
                - memberName: 이름
                - memberAge: 나이
                - memberGender: 성별 (M/F)
                - memberAddress: 거주지
                - memberGroup: 회원 그룹 (ADMIN/USER)
                - useYn: 사용여부 (0:Y, 1:N)
                
                **자동 설정**:
                - updDt: 시스템 현재시간
                """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "수정 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청"),
            @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없음")
    })
    @PutMapping("/{memberId}")
    public ResponseEntity<Map<String, Object>> updateMember(
            @Parameter(description = "회원 아이디", required = true, example = "user01")
            @PathVariable String memberId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "수정할 회원 정보",
                    required = true,
                    content = @Content(schema = @Schema(implementation = MemberUpdateDto.class))
            )
            @Valid @RequestBody MemberUpdateDto updateDto) {
        Map<String, Object> response = new HashMap<>();
        try {
            MemberResponseDto member = memberService.updateMember(memberId, updateDto);
            response.put("success", true);
            response.put("message", "회원이 성공적으로 수정되었습니다");
            response.put("data", member);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "회원 수정 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(
            summary = "회원 삭제 (Delete)",
            description = """
                회원을 삭제합니다. (논리적 삭제)
                
                **삭제 방식**: 실제 DB에서 삭제되지 않고, 사용여부(useYn)만 Y(0) → N(1)로 변경됩니다.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "삭제 성공"),
            @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없음")
    })
    @DeleteMapping("/{memberId}")
    public ResponseEntity<Map<String, Object>> deleteMember(
            @Parameter(description = "회원 아이디", required = true, example = "user01")
            @PathVariable String memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            memberService.deleteMember(memberId);
            response.put("success", true);
            response.put("message", "회원이 성공적으로 삭제되었습니다 (useYn: Y → N)");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "회원 삭제 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
