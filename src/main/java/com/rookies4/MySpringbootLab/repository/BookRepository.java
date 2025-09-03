package com.rookies4.MySpringbootLab.repository;

import com.rookies4.MySpringbootLab.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByTitleContainingIgnoreCase(String title);

    @EntityGraph(attributePaths = "bookDetail")
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdWithBookDetail(@Param("id") Long id);

    @EntityGraph(attributePaths = "bookDetail")
    @Query("SELECT b FROM Book b WHERE b.isbn = :isbn")
    Optional<Book> findByIsbnWithBookDetail(@Param("isbn") String isbn);

    List<Book> findByPublisherId(Long publisherId);

    Long countByPublisherId(@Param("publisherId") Long publisherId);

    @Query("""
           SELECT b FROM Book b
           LEFT JOIN FETCH b.bookDetail
           LEFT JOIN FETCH b.publisher
           WHERE b.id = :id
           """)
    Optional<Book> findByIdWithAllDetails(@Param("id") Long id);

    List<Book> findByAuthor(String 홍길동);
}
