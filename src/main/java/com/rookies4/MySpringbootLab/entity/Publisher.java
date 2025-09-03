package com.rookies4.MySpringbootLab.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "publishers")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "books")
public class Publisher {

    @Setter
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(nullable = false, unique = true, length = 200)
    private String name;

    @Setter
    private LocalDate establishedDate;

    @Setter
    @Column(length = 500)
    private String address;

    @OneToMany(
            mappedBy = "publisher",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<Book> books = new ArrayList<>();

    public void addBook(Book book) {
        if (book == null) return;
        if (!this.books.contains(book)) {
            this.books.add(book);
        }
        if (book.getPublisher() != this) {
            book.setPublisher(this);
        }
    }

    public void removeBook(Book book) {
        if (book == null) return;
        if (this.books.remove(book)) {
            if (book.getPublisher() == this) {
                book.setPublisher(null);
            }
        }
    }

}
