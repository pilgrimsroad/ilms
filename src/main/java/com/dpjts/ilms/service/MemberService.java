package com.dpjts.ilms.service;

import com.dpjts.ilms.dto.MemberRequestDto;
import com.dpjts.ilms.dto.MemberResponseDto;
import com.dpjts.ilms.dto.MemberUpdateDto;
import com.dpjts.ilms.entity.Member;
import com.dpjts.ilms.entity.MemberGroup;
import com.dpjts.ilms.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public MemberResponseDto createMember(MemberRequestDto requestDto) {
        String memberId = requireNonBlank(requestDto.getMemberId(), "회원 아이디는 필수입니다");
        if (memberRepository.existsByMemberId(memberId)) {
            throw new IllegalArgumentException("이미 존재하는 회원 아이디입니다: " + memberId);
        }

        Member member = Member.builder()
                .memberId(memberId)
                .memberPassword(passwordEncoder.encode(
                        requireNonBlank(requestDto.getMemberPassword(), "비밀번호는 필수입니다")
                ))
                .memberName(requireNonBlank(requestDto.getMemberName(), "이름은 필수입니다"))
                .memberAge(requestDto.getMemberAge())
                .memberGender(normalizeGender(requireNonBlank(requestDto.getMemberGender(), "성별은 필수입니다")))
                .memberAddress(requireNonBlank(requestDto.getMemberAddress(), "거주지는 필수입니다"))
                .memberGroup(requestDto.getMemberGroup())
                .useYn(0)
                .build();

        Member saved = memberRepository.save(Objects.requireNonNull(member, "member는 null일 수 없습니다"));
        log.debug("회원 등록 완료: memberId={}, group={}", saved.getMemberId(), saved.getMemberGroup());
        return MemberResponseDto.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<MemberResponseDto> getAllMembers() {
        return memberRepository.findAll().stream()
                .map(MemberResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MemberResponseDto getMemberById(String memberId) {
        String trimmedId = requireNonBlank(memberId, "회원 아이디는 필수입니다");
        Member member = memberRepository.findById(Objects.requireNonNull(trimmedId, "회원 아이디는 필수입니다"))
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다: " + trimmedId));
        return MemberResponseDto.fromEntity(member);
    }

    @Transactional
    public MemberResponseDto updateMember(String memberId, MemberUpdateDto updateDto) {
        String trimmedId = requireNonBlank(memberId, "회원 아이디는 필수입니다");
        Member member = memberRepository.findById(Objects.requireNonNull(trimmedId, "회원 아이디는 필수입니다"))
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다: " + trimmedId));

        boolean hasUpdate = false;

        if (updateDto.getMemberPassword() != null) {
            String password = updateDto.getMemberPassword().trim();
            if (password.isEmpty()) {
                throw new IllegalArgumentException("비밀번호는 빈 값일 수 없습니다");
            }
            member.setMemberPassword(passwordEncoder.encode(password));
            hasUpdate = true;
        }

        if (updateDto.getMemberName() != null) {
            String name = updateDto.getMemberName().trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("이름은 빈 값일 수 없습니다");
            }
            member.setMemberName(name);
            hasUpdate = true;
        }

        if (updateDto.getMemberAge() != null) {
            Integer age = updateDto.getMemberAge();
            if (age < 0 || age > 150) {
                throw new IllegalArgumentException("나이는 0~150 사이여야 합니다");
            }
            member.setMemberAge(age);
            hasUpdate = true;
        }

        if (updateDto.getMemberGender() != null) {
            member.setMemberGender(normalizeGender(updateDto.getMemberGender()));
            hasUpdate = true;
        }

        if (updateDto.getMemberAddress() != null) {
            String address = updateDto.getMemberAddress().trim();
            if (address.isEmpty()) {
                throw new IllegalArgumentException("거주지는 빈 값일 수 없습니다");
            }
            member.setMemberAddress(address);
            hasUpdate = true;
        }

        if (updateDto.getMemberGroup() != null) {
            MemberGroup group = updateDto.getMemberGroup();
            member.setMemberGroup(group);
            hasUpdate = true;
        }

        if (updateDto.getUseYn() != null) {
            Integer useYn = updateDto.getUseYn();
            if (useYn != 0 && useYn != 1) {
                throw new IllegalArgumentException("사용여부(useYn)는 0, 1 중 하나여야 합니다");
            }
            member.setUseYn(useYn);
            hasUpdate = true;
        }

        if (!hasUpdate) {
            throw new IllegalArgumentException("수정할 항목이 없습니다. 비밀번호, 이름, 나이, 성별, 거주지, 그룹, 사용여부 중 하나 이상을 입력해주세요");
        }

        member.setUpdDt(LocalDateTime.now());
        Member updated = memberRepository.save(member);
        return MemberResponseDto.fromEntity(updated);
    }

    @Transactional
    public void deleteMember(String memberId) {
        String trimmedId = requireNonBlank(memberId, "회원 아이디는 필수입니다");
        Member member = memberRepository.findById(Objects.requireNonNull(trimmedId, "회원 아이디는 필수입니다"))
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다: " + trimmedId));
        member.setUseYn(1);
        member.setUpdDt(LocalDateTime.now());
        memberRepository.save(member);
    }

    private String normalizeGender(String rawGender) {
        String gender = rawGender == null ? null : rawGender.trim().toUpperCase();
        if (gender == null || (!"M".equals(gender) && !"F".equals(gender))) {
            throw new IllegalArgumentException("성별은 M 또는 F만 입력 가능합니다");
        }
        return gender;
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
