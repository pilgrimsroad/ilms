package com.dpjts.ilms.repository;

import com.dpjts.ilms.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, String> {
    
    // 전체 조회 (EntityGraph 사용)
    @EntityGraph(attributePaths = {"bookCategories", "bookCategories.category"})
    List<Book> findAllBy();
    
    // 도서명으로 검색
    @EntityGraph(attributePaths = {"bookCategories", "bookCategories.category"})
    List<Book> findByBookTitleContaining(String bookTitle);
    
    // 지은이로 검색
    @EntityGraph(attributePaths = {"bookCategories", "bookCategories.category"})
    List<Book> findByBookAuthorContaining(String bookAuthor);
    
    // 카테고리명으로 검색 (N:M 관계)
    @EntityGraph(attributePaths = {"bookCategories", "bookCategories.category"})
    List<Book> findByBookCategoriesCategoryCategoryNameContaining(String categoryName);
    
    // 복합 검색 (도서명 + 지은이)
    @EntityGraph(attributePaths = {"bookCategories", "bookCategories.category"})
    List<Book> findByBookTitleContainingAndBookAuthorContaining(String bookTitle, String bookAuthor);
    
    // 복합 검색 (카테고리명 + 도서명)
    @EntityGraph(attributePaths = {"bookCategories", "bookCategories.category"})
    List<Book> findByBookCategoriesCategoryCategoryNameContainingAndBookTitleContaining(String categoryName, String bookTitle);
}

