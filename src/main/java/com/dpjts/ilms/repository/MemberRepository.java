package com.dpjts.ilms.repository;

import com.dpjts.ilms.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository extends JpaRepository<Member, String> {
    boolean existsByMemberId(String memberId);
}
