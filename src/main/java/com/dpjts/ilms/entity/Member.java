package com.dpjts.ilms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "members")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Member {

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "member_id", length = 50, nullable = false)
    private String memberId;

    @Column(name = "member_password", length = 255, nullable = false)
    private String memberPassword;

    @Column(name = "member_name", length = 100, nullable = false)
    private String memberName;

    @Column(name = "member_age", nullable = false)
    private Integer memberAge;

    @Column(name = "member_gender", length = 10, nullable = false)
    private String memberGender;

    @Column(name = "member_address", length = 200, nullable = false)
    private String memberAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "member_group", length = 20, nullable = false)
    private MemberGroup memberGroup;

    @Builder.Default
    @Column(name = "use_yn", nullable = false)
    private Integer useYn = 0; // 0: Y(사용), 1: N(미사용)

    @CreationTimestamp
    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;

    @Column(name = "upd_dt")
    private LocalDateTime updDt;
}
