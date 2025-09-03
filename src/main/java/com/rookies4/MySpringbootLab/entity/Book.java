package com.rookies4.MySpringbootLab.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "book",
        indexes = {
                @Index(name = "idx_book_isbn", columnList = "isbn", unique = true),
                @Index(name = "idx_book_author", columnList = "author"),
                @Index(name = "idx_book_publisher", columnList = "publisher_id") // 🔹 publisher 검색용 인덱스
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"bookDetail", "publisher"})
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 100)
    private String author;

    @Column(nullable = false, length = 20, unique = true)
    private String isbn;

    @Column(nullable = false)
    private LocalDate publishDate;

    @Column(nullable = false)
    private Integer price;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id")
    private Publisher publisher;


    @OneToOne(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private BookDetail bookDetail;


    public Book(String title, String author, String isbn, LocalDate publishDate, Integer price) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishDate = publishDate;
        this.price = price;
    }

    public void setBookDetailSync(BookDetail detail) {
        this.bookDetail = detail;
        if (detail != null) detail.setBook(this);
    }

    public void removeBookDetail() {
        if (this.bookDetail != null) {
            this.bookDetail.setBook(null);
            this.bookDetail = null;
        }
    }

    public void changePublisher(Publisher publisher) {
        this.publisher = publisher;
    }
}
