package com.dpjts.ilms.controller;

import com.dpjts.ilms.dto.MemberRequestDto;
import com.dpjts.ilms.dto.MemberResponseDto;
import com.dpjts.ilms.dto.MemberUpdateDto;
import com.dpjts.ilms.entity.MemberGroup;
import com.dpjts.ilms.service.MemberService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Objects;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MemberController.class)
@DisplayName("회원 컨트롤러 테스트")
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MemberService memberService;

    @Test
    @DisplayName("회원 등록 성공")
    void createMember_Success() throws Exception {
        MemberRequestDto requestDto = MemberRequestDto.builder()
                .memberId("user01")
                .memberPassword("password1234")
                .memberName("홍길동")
                .memberAge(28)
                .memberGender("M")
                .memberAddress("서울시 강남구")
                .memberGroup(MemberGroup.USER)
                .build();

        MemberResponseDto responseDto = MemberResponseDto.builder()
                .memberId("user01")
                .memberName("홍길동")
                .memberAge(28)
                .memberGender("M")
                .memberAddress("서울시 강남구")
                .memberGroup(MemberGroup.USER)
                .useYn(0)
                .build();

        BDDMockito.given(memberService.createMember(ArgumentMatchers.any(MemberRequestDto.class)))
                .willReturn(responseDto);

        mockMvc.perform(post("/members")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(requestDto))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.memberId").value("user01"));
    }

    @Test
    @DisplayName("회원 등록 실패 - 유효성 검증")
    void createMember_Fail_Validation() throws Exception {
        MemberRequestDto requestDto = MemberRequestDto.builder()
                .memberId("user01")
                .build();

        mockMvc.perform(post("/members")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(requestDto))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("전체 회원 조회 성공")
    void getAllMembers_Success() throws Exception {
        MemberResponseDto responseDto = MemberResponseDto.builder()
                .memberId("user01")
                .memberName("홍길동")
                .memberGroup(MemberGroup.USER)
                .useYn(0)
                .build();

        BDDMockito.given(memberService.getAllMembers()).willReturn(List.of(responseDto));

        mockMvc.perform(get("/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.count").value(1));
    }

    @Test
    @DisplayName("회원 상세 조회 실패 - 존재하지 않는 회원")
    void getMemberById_Fail_NotFound() throws Exception {
        BDDMockito.given(memberService.getMemberById("notFound"))
                .willThrow(new IllegalArgumentException("회원을 찾을 수 없습니다: notFound"));

        mockMvc.perform(get("/members/notFound"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("회원을 찾을 수 없습니다: notFound"));
    }

    @Test
    @DisplayName("회원 수정 성공")
    void updateMember_Success() throws Exception {
        MemberUpdateDto updateDto = MemberUpdateDto.builder()
                .memberAddress("서울시 송파구")
                .memberGroup(MemberGroup.ADMIN)
                .build();

        MemberResponseDto responseDto = MemberResponseDto.builder()
                .memberId("user01")
                .memberAddress("서울시 송파구")
                .memberGroup(MemberGroup.ADMIN)
                .useYn(0)
                .build();

        BDDMockito.given(memberService.updateMember(any(String.class), any(MemberUpdateDto.class)))
                .willReturn(responseDto);

        mockMvc.perform(put("/members/user01")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(updateDto))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.memberGroup").value("ADMIN"));
    }

    @Test
    @DisplayName("회원 삭제 성공")
    void deleteMember_Success() throws Exception {
        BDDMockito.willDoNothing().given(memberService).deleteMember("user01");

        mockMvc.perform(delete("/members/user01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(memberService).deleteMember("user01");
    }
}
