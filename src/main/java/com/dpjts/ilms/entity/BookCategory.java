package com.dpjts.ilms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "book_categories")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"book", "category"})
public class BookCategory {
    
    @EmbeddedId
    @EqualsAndHashCode.Include
    private BookCategoryId id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("bookCode")
    @JoinColumn(name = "book_code")
    private Book book;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("categoryCode")
    @JoinColumn(name = "category_code")
    private Category category;
    
    @CreationTimestamp
    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;
    
    public BookCategory(Book book, Category category) {
        this.id = new BookCategoryId(book.getBookCode(), category.getCategoryCode());
        this.book = book;
        this.category = category;
    }
}

