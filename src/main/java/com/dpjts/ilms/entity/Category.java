package com.dpjts.ilms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "bookCategories")
public class Category {
    
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "category_code", length = 8)
    private String categoryCode; // C + 일련번호(4자리)
    
    @Column(name = "category_name", nullable = false, length = 100, unique = true)
    private String categoryName;
    
    @Column(name = "category_description", length = 500)
    private String categoryDescription;
    
    @Builder.Default
    @Column(name = "use_yn", nullable = false)
    private Integer useYn = 0; // 0: Y(사용), 1: N(미사용)
    
    @CreationTimestamp
    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;
    
    @Column(name = "reg_ps", length = 100)
    private String regPs;
    
    @OneToMany(mappedBy = "category")
    @Builder.Default
    private Set<BookCategory> bookCategories = new HashSet<>();
}

