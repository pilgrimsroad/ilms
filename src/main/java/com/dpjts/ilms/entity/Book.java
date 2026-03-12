package com.dpjts.ilms.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "bookCategories")
public class Book {
    
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "book_code", length = 12)
    private String bookCode; // B+년도(4자리)+일련번호(7자리) = 총 12자
    
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<BookCategory> bookCategories = new HashSet<>();
    
    @Column(name = "book_title", nullable = false, length = 1000)
    private String bookTitle;
    
    @Column(name = "book_author", nullable = false, length = 100)
    private String bookAuthor;
    
    @Builder.Default
    @Column(name = "book_status", nullable = false)
    private Integer bookStatus = 0; // 0: 등록(default), 1: 대여가능, 2: 대여중, 3: 중단, 99: 기타
    
    @Builder.Default
    @Column(name = "use_yn", nullable = false)
    private Integer useYn = 0; // 0: Y(사용, default), 1: N(미사용)
    
    @CreationTimestamp
    @Column(name = "book_reg_dt", nullable = false, updatable = false)
    private LocalDateTime bookRegDt;
    
    @Column(name = "book_reg_ps", length = 100)
    private String bookRegPs;
    
    @Column(name = "book_suspended_dt")
    private LocalDateTime bookSuspendedDt;
    
    @Column(name = "book_suspended_rs")
    private Integer bookSuspendedRs; // 1: 훼손, 2: 분실, 99: 기타
    
    @Column(name = "book_rental_start_dt")
    private LocalDateTime bookRentalStartDt;
    
    @Column(name = "book_rental_end_dt")
    private LocalDateTime bookRentalEndDt;
    
    @Column(name = "book_upd_dt")
    private LocalDateTime bookUpdDt;
    
    @Column(name = "book_upd_ps", length = 100)
    private String bookUpdPs;
    
    // 편의 메서드: 카테고리 추가
    public void addCategory(Category category) {
        BookCategory bookCategory = new BookCategory(this, category);
        bookCategories.add(bookCategory);
    }
    
    // 편의 메서드: 카테고리 제거
    public void removeCategory(Category category) {
        bookCategories.removeIf(bc -> 
            bc.getCategory().getCategoryCode().equals(category.getCategoryCode())
        );
    }
    
    // 편의 메서드: 모든 카테고리 제거
    public void clearCategories() {
        bookCategories.clear();
    }
    
    // 편의 메서드: 카테고리 목록 가져오기
    public Set<Category> getCategories() {
        return bookCategories.stream()
            .map(BookCategory::getCategory)
            .collect(Collectors.toSet());
    }
}

