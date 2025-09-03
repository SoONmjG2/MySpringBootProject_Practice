package com.rookies4.MySpringbootLab.repository;

import com.rookies4.MySpringbootLab.entity.BookDetail;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookDetailRepository extends JpaRepository<BookDetail, Long> {

    // BookDetail id로 조회하면서 Book 같이 로딩
    @EntityGraph(attributePaths = "book")
    @Query("SELECT bd FROM BookDetail bd WHERE bd.id = :id")
    Optional<BookDetail> findByIdWithBook(@Param("id") Long id);

    // 특정 Book id로 BookDetail 조회
    Optional<BookDetail> findByBookId(Long bookId);

    // 출판사로 BookDetail 조회
    List<BookDetail> findByPublisherContainingIgnoreCase(String publisher);
}
