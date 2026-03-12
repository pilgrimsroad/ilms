package com.dpjts.ilms.controller;

import com.dpjts.ilms.dto.AuthLoginRequestDto;
import com.dpjts.ilms.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@DisplayName("인증 컨트롤러 테스트")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    @DisplayName("로그인 성공")
    void login_Success() throws Exception {
        AuthLoginRequestDto requestDto = AuthLoginRequestDto.builder()
                .memberId("admin01")
                .memberPassword("admin1234")
                .build();

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "admin01",
                "admin1234",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        BDDMockito.given(authenticationManager.authenticate(BDDMockito.any()))
                .willReturn(authentication);
        BDDMockito.given(jwtTokenProvider.generateAccessToken(authentication))
                .willReturn("test.jwt.token");
        BDDMockito.given(jwtTokenProvider.getAccessTokenValidityMs())
                .willReturn(3600000L);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("test.jwt.token"))
                .andExpect(jsonPath("$.data.memberGroup").value("ADMIN"));
    }

    @Test
    @DisplayName("로그인 실패 - 잘못된 자격증명")
    void login_Fail_BadCredentials() throws Exception {
        AuthLoginRequestDto requestDto = AuthLoginRequestDto.builder()
                .memberId("user01")
                .memberPassword("wrong")
                .build();

        BDDMockito.given(authenticationManager.authenticate(BDDMockito.any()))
                .willThrow(new BadCredentialsException("bad"));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"));
    }

    @Test
    @DisplayName("로그아웃 성공")
    void logout_Success() throws Exception {
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
