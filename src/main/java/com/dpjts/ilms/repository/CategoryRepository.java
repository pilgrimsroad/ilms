package com.dpjts.ilms.repository;

import com.dpjts.ilms.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, String> {
    
    // 사용 중인 카테고리 목록 조회
    List<Category> findByUseYn(Integer useYn);
    
    // 카테고리명 중복 체크
    boolean existsByCategoryName(String categoryName);
    
    // 카테고리 코드로 시작하는 것 찾기 (최대값 조회용)
    List<Category> findByCategoryCodeStartingWith(String prefix);
}

