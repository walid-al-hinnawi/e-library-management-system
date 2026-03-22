package com.testingSecurity.beCareful.book;


import com.testingSecurity.beCareful.category.Category;
import com.testingSecurity.beCareful.common.BaseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Tag(name = "BOOK")
@EntityListeners(AuditingEntityListener.class)
public class Book extends BaseEntity {

    @Column(name = "NAME", nullable = false)
    private String name;

    @Column(name = "AUTHOR", nullable = false)
    private String author;

    @Lob
    @Column(name = "DESCRIPTION", columnDefinition = "TEXT")
    private String description;

    private String isbn;

    private String bookCover;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String bookFile;

    @Column(nullable = false)
    private boolean shareable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
}
