package com.dpjts.ilms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookCategoryId implements Serializable {
    
    @Column(name = "book_code", length = 12)
    private String bookCode;
    
    @Column(name = "category_code", length = 5)
    private String categoryCode;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BookCategoryId that = (BookCategoryId) o;
        return Objects.equals(bookCode, that.bookCode) &&
               Objects.equals(categoryCode, that.categoryCode);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(bookCode, categoryCode);
    }
}

