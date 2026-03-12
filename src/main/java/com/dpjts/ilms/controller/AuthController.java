package com.dpjts.ilms.controller;

import com.dpjts.ilms.dto.AuthLoginRequestDto;
import com.dpjts.ilms.dto.AuthLoginResponseDto;
import com.dpjts.ilms.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "인증", description = "로그인/로그아웃 API")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Operation(
            summary = "로그인",
            description = """
                아이디/비밀번호가 일치하면 JWT 액세스 토큰을 발급합니다.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "로그인 성공"),
            @ApiResponse(responseCode = "401", description = "로그인 실패")
    })
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "로그인 정보",
                    required = true,
                    content = @Content(schema = @Schema(implementation = AuthLoginRequestDto.class))
            )
            @Valid @RequestBody AuthLoginRequestDto requestDto) {
        Map<String, Object> response = new HashMap<>();
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            requestDto.getMemberId(),
                            requestDto.getMemberPassword()
                    )
            );

            String accessToken = jwtTokenProvider.generateAccessToken(authentication);
            String role = authentication.getAuthorities().stream()
                    .findFirst()
                    .map(GrantedAuthority::getAuthority)
                    .orElse("ROLE_USER");

            AuthLoginResponseDto data = AuthLoginResponseDto.builder()
                    .accessToken(accessToken)
                    .tokenType("Bearer")
                    .expiresInMs(jwtTokenProvider.getAccessTokenValidityMs())
                    .memberId(authentication.getName())
                    .memberGroup(role.replace("ROLE_", ""))
                    .build();

            response.put("success", true);
            response.put("message", "로그인 성공");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            response.put("success", false);
            response.put("error", "INVALID_CREDENTIALS");
            response.put("message", "아이디 또는 비밀번호가 올바르지 않습니다");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @Operation(
            summary = "로그아웃",
            description = """
                JWT 방식은 서버 세션이 없으므로 클라이언트에서 토큰을 폐기합니다.
                """
    )
    @ApiResponse(responseCode = "200", description = "로그아웃 처리")
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "로그아웃 처리 완료 (토큰은 클라이언트에서 폐기)");
        return ResponseEntity.ok(response);
    }
}
