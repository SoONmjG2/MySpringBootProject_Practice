package com.rookies4.MySpringbootLab.service;

import com.rookies4.MySpringbootLab.controller.dto.BookDTO;
import com.rookies4.MySpringbootLab.entity.Book;
import com.rookies4.MySpringbootLab.entity.BookDetail;
import com.rookies4.MySpringbootLab.exception.BusinessException;
import com.rookies4.MySpringbootLab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    /** 모든 책 조회 */
    public List<BookDTO.Response> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    /** ID로 책 조회 (BookDetail 포함) */
    public BookDTO.Response getBookById(Long id) {
        Book book = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException("Book Not Found", HttpStatus.NOT_FOUND));
        return BookDTO.Response.fromEntity(book);
    }

    /** ISBN으로 책 조회 (BookDetail 포함) */
    public BookDTO.Response getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbnWithBookDetail(isbn)
                .orElseThrow(() -> new BusinessException("Book Not Found", HttpStatus.NOT_FOUND));
        return BookDTO.Response.fromEntity(book);
    }

    /** 저자로 책 검색 */
    public List<BookDTO.Response> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    /** 제목 검색 */
    public List<BookDTO.Response> getBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    /** ISBN 중복 검사 */
    public boolean existsByIsbn(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }

    /** 책 등록 */
    @Transactional
    public BookDTO.Response createBook(BookDTO.Request request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException("이미 존재하는 ISBN입니다.", HttpStatus.CONFLICT);
        }

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .build();

        if (request.getDetailRequest() != null) {
            BookDetail detail = BookDetail.builder()
                    .description(request.getDetailRequest().getDescription())
                    .language(request.getDetailRequest().getLanguage())
                    .pageCount(request.getDetailRequest().getPageCount())
                    .publisher(request.getDetailRequest().getPublisher())
                    .coverImageUrl(request.getDetailRequest().getCoverImageUrl())
                    .edition(request.getDetailRequest().getEdition())
                    .book(book)
                    .build();
            book.setBookDetail(detail);
        }

        Book saved = bookRepository.save(book);
        return BookDTO.Response.fromEntity(saved);
    }

    /** 전체 수정 (PUT) */
    @Transactional
    public BookDTO.Response updateBook(Long id, BookDTO.Request request) {
        Book existBook = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException("Book Not Found", HttpStatus.NOT_FOUND));

        existBook.setTitle(request.getTitle());
        existBook.setAuthor(request.getAuthor());
        existBook.setIsbn(request.getIsbn());
        existBook.setPrice(request.getPrice());
        existBook.setPublishDate(request.getPublishDate());

        if (request.getDetailRequest() != null) {
            BookDetail detail = existBook.getBookDetail();
            if (detail == null) {
                detail = BookDetail.builder().book(existBook).build();
                existBook.setBookDetail(detail);
            }
            detail.setDescription(request.getDetailRequest().getDescription());
            detail.setLanguage(request.getDetailRequest().getLanguage());
            detail.setPageCount(request.getDetailRequest().getPageCount());
            detail.setPublisher(request.getDetailRequest().getPublisher());
            detail.setCoverImageUrl(request.getDetailRequest().getCoverImageUrl());
            detail.setEdition(request.getDetailRequest().getEdition());
        }

        return BookDTO.Response.fromEntity(existBook);
    }

    /** 부분 수정 (PATCH - Book 일부 필드만) */
    @Transactional
    public BookDTO.Response patchBook(Long id, BookDTO.Request request) {
        Book existBook = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException("Book Not Found", HttpStatus.NOT_FOUND));

        if (request.getTitle() != null) existBook.setTitle(request.getTitle());
        if (request.getAuthor() != null) existBook.setAuthor(request.getAuthor());
        if (request.getIsbn() != null) {
            if (!existBook.getIsbn().equals(request.getIsbn()) &&
                    bookRepository.existsByIsbn(request.getIsbn())) {
                throw new BusinessException("이미 존재하는 ISBN입니다.", HttpStatus.CONFLICT);
            }
            existBook.setIsbn(request.getIsbn());
        }
        if (request.getPrice() != null) existBook.setPrice(request.getPrice());
        if (request.getPublishDate() != null) existBook.setPublishDate(request.getPublishDate());

        if (request.getDetailRequest() != null) {
            BookDetail detail = existBook.getBookDetail();
            if (detail == null) {
                detail = BookDetail.builder().book(existBook).build();
                existBook.setBookDetail(detail);
            }
            if (request.getDetailRequest().getDescription() != null)
                detail.setDescription(request.getDetailRequest().getDescription());
            if (request.getDetailRequest().getLanguage() != null)
                detail.setLanguage(request.getDetailRequest().getLanguage());
            if (request.getDetailRequest().getPageCount() != null)
                detail.setPageCount(request.getDetailRequest().getPageCount());
            if (request.getDetailRequest().getPublisher() != null)
                detail.setPublisher(request.getDetailRequest().getPublisher());
            if (request.getDetailRequest().getCoverImageUrl() != null)
                detail.setCoverImageUrl(request.getDetailRequest().getCoverImageUrl());
            if (request.getDetailRequest().getEdition() != null)
                detail.setEdition(request.getDetailRequest().getEdition());
        }

        return BookDTO.Response.fromEntity(existBook);
    }

    /** 부분 수정 (PATCH - BookDetail만) */
    @Transactional
    public BookDTO.Response patchBookDetail(Long id, BookDTO.BookDetailDTO request) {
        Book existBook = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException("Book Not Found", HttpStatus.NOT_FOUND));

        BookDetail detail = existBook.getBookDetail();
        if (detail == null) {
            detail = BookDetail.builder().book(existBook).build();
            existBook.setBookDetail(detail);
        }

        if (request.getDescription() != null) detail.setDescription(request.getDescription());
        if (request.getLanguage() != null) detail.setLanguage(request.getLanguage());
        if (request.getPageCount() != null) detail.setPageCount(request.getPageCount());
        if (request.getPublisher() != null) detail.setPublisher(request.getPublisher());
        if (request.getCoverImageUrl() != null) detail.setCoverImageUrl(request.getCoverImageUrl());
        if (request.getEdition() != null) detail.setEdition(request.getEdition());

        return BookDTO.Response.fromEntity(existBook);
    }

    /** 책 삭제 */
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Book Not Found", HttpStatus.NOT_FOUND));
        bookRepository.delete(book);
    }
}
