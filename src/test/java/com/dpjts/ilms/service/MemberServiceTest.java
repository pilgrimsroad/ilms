package com.dpjts.ilms.service;

import com.dpjts.ilms.dto.MemberRequestDto;
import com.dpjts.ilms.dto.MemberResponseDto;
import com.dpjts.ilms.dto.MemberUpdateDto;
import com.dpjts.ilms.entity.Member;
import com.dpjts.ilms.entity.MemberGroup;
import com.dpjts.ilms.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("회원 서비스 테스트")
@SuppressWarnings({"NullAway", "nullness"})
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private MemberService memberService;

    private Member testMember;

    @BeforeEach
    void setUp() {
        testMember = Member.builder()
                .memberId("user01")
                .memberPassword("$2a$10$hashed")
                .memberName("홍길동")
                .memberAge(28)
                .memberGender("M")
                .memberAddress("서울시 강남구")
                .memberGroup(MemberGroup.USER)
                .useYn(0)
                .build();
    }

    @Test
    @DisplayName("회원 생성 성공")
    void createMember_Success() {
        MemberRequestDto requestDto = MemberRequestDto.builder()
                .memberId("user01")
                .memberPassword("password1234")
                .memberName("홍길동")
                .memberAge(28)
                .memberGender("M")
                .memberAddress("서울시 강남구")
                .memberGroup(MemberGroup.USER)
                .build();

        given(memberRepository.existsByMemberId("user01")).willReturn(false);
        given(passwordEncoder.encode("password1234")).willReturn("$2a$10$hashed");
        given(memberRepository.save(Objects.requireNonNull(testMember))).willReturn(testMember);

        MemberResponseDto result = memberService.createMember(requestDto);

        assertThat(result).isNotNull();
        assertThat(result.getMemberId()).isEqualTo("user01");
        assertThat(result.getMemberGroup()).isEqualTo(MemberGroup.USER);
        verify(passwordEncoder).encode("password1234");
        verify(memberRepository).save(Objects.requireNonNull(testMember));
    }

    @Test
    @DisplayName("회원 생성 실패 - 중복 아이디")
    void createMember_Fail_DuplicateId() {
        MemberRequestDto requestDto = MemberRequestDto.builder()
                .memberId("user01")
                .memberPassword("password1234")
                .memberName("홍길동")
                .memberAge(28)
                .memberGender("M")
                .memberAddress("서울시 강남구")
                .memberGroup(MemberGroup.USER)
                .build();

        given(memberRepository.existsByMemberId("user01")).willReturn(true);

        assertThatThrownBy(() -> memberService.createMember(requestDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("이미 존재하는 회원 아이디입니다");

        verify(memberRepository, never()).save(Objects.requireNonNull(testMember));
    }

    @Test
    @DisplayName("전체 회원 조회 성공")
    void getAllMembers_Success() {
        given(memberRepository.findAll()).willReturn(List.of(testMember));

        List<MemberResponseDto> results = memberService.getAllMembers();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getMemberId()).isEqualTo("user01");
    }

    @Test
    @DisplayName("회원 상세 조회 성공")
    void getMemberById_Success() {
        given(memberRepository.findById("user01")).willReturn(Optional.of(testMember));

        MemberResponseDto result = memberService.getMemberById("user01");

        assertThat(result).isNotNull();
        assertThat(result.getMemberName()).isEqualTo("홍길동");
    }

    @Test
    @DisplayName("회원 수정 성공")
    void updateMember_Success() {
        MemberUpdateDto updateDto = MemberUpdateDto.builder()
                .memberPassword("newPassword1234")
                .memberAddress("서울시 송파구")
                .memberGroup(MemberGroup.ADMIN)
                .build();

        given(memberRepository.findById("user01")).willReturn(Optional.of(testMember));
        given(passwordEncoder.encode("newPassword1234")).willReturn("$2a$10$new");
        given(memberRepository.save(Objects.requireNonNull(testMember))).willReturn(testMember);

        MemberResponseDto result = memberService.updateMember("user01", updateDto);

        assertThat(result).isNotNull();
        assertThat(result.getMemberGroup()).isEqualTo(MemberGroup.ADMIN);
        assertThat(result.getMemberAddress()).isEqualTo("서울시 송파구");
        verify(passwordEncoder).encode("newPassword1234");
    }

    @Test
    @DisplayName("회원 수정 실패 - 수정 항목 없음")
    void updateMember_Fail_NoUpdateFields() {
        MemberUpdateDto updateDto = new MemberUpdateDto();
        given(memberRepository.findById("user01")).willReturn(Optional.of(testMember));

        assertThatThrownBy(() -> memberService.updateMember("user01", updateDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("수정할 항목이 없습니다");
    }

    @Test
    @DisplayName("회원 삭제 성공 - 논리적 삭제")
    void deleteMember_Success() {
        given(memberRepository.findById("user01")).willReturn(Optional.of(testMember));
        given(memberRepository.save(Objects.requireNonNull(testMember))).willReturn(testMember);

        memberService.deleteMember("user01");

        assertThat(testMember.getUseYn()).isEqualTo(1);
        verify(memberRepository).save(Objects.requireNonNull(testMember));
    }
}
