package com.rookies4.MySpringbootLab.service;

import com.rookies4.MySpringbootLab.controller.dto.BookDTO;
import com.rookies4.MySpringbootLab.entity.Book;
import com.rookies4.MySpringbootLab.entity.BookDetail;
import com.rookies4.MySpringbootLab.entity.Publisher;
import com.rookies4.MySpringbootLab.exception.BusinessException;
import com.rookies4.MySpringbootLab.repository.BookRepository;
import com.rookies4.MySpringbootLab.repository.PublisherRepository;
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
    private final PublisherRepository publisherRepository;

    public List<BookDTO.Response> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    public BookDTO.Response getBookById(Long id) {
        Book book = bookRepository.findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id, HttpStatus.NOT_FOUND));
        return BookDTO.Response.fromEntity(book);
    }

    public BookDTO.Response getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbnWithBookDetail(isbn)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with ISBN: " + isbn, HttpStatus.NOT_FOUND));
        return BookDTO.Response.fromEntity(book);
    }

    public List<BookDTO.Response> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }


    public List<BookDTO.Response> getBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }


    public List<BookDTO.Response> getBooksByPublisherId(Long publisherId) {
        if (!publisherRepository.existsById(publisherId)) {
            throw new BusinessException(
                    "Publisher not found with id: " + publisherId, HttpStatus.NOT_FOUND);
        }
        return bookRepository.findByPublisherId(publisherId).stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    public boolean existsByIsbn(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }


    @Transactional
    public BookDTO.Response createBook(BookDTO.Request request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    "Book already exists with ISBN: " + request.getIsbn(), HttpStatus.CONFLICT);
        }

        Long pid = request.getPublisherId();
        Publisher publisher = publisherRepository.findById(pid)
                .orElseThrow(() -> new BusinessException(
                        "Publisher not found with id: " + pid, HttpStatus.NOT_FOUND));

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .publisher(publisher)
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

    @Transactional
    public BookDTO.Response updateBook(Long id, BookDTO.Request request) {
        Book existBook = bookRepository.findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id, HttpStatus.NOT_FOUND));

        if (!existBook.getIsbn().equals(request.getIsbn())
                && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    "Book already exists with ISBN: " + request.getIsbn(), HttpStatus.CONFLICT);
        }

        Long pid = request.getPublisherId();
        Publisher publisher = publisherRepository.findById(pid)
                .orElseThrow(() -> new BusinessException(
                        "Publisher not found with id: " + pid, HttpStatus.NOT_FOUND));
        existBook.setPublisher(publisher);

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

    @Transactional
    public BookDTO.Response patchBook(Long id, BookDTO.Request request) {
        Book existBook = bookRepository.findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id, HttpStatus.NOT_FOUND));

        if (request.getTitle() != null) existBook.setTitle(request.getTitle());
        if (request.getAuthor() != null) existBook.setAuthor(request.getAuthor());

        if (request.getIsbn() != null) {
            if (!existBook.getIsbn().equals(request.getIsbn())
                    && bookRepository.existsByIsbn(request.getIsbn())) {
                throw new BusinessException(
                        "Book already exists with ISBN: " + request.getIsbn(), HttpStatus.CONFLICT);
            }
            existBook.setIsbn(request.getIsbn());
        }

        if (request.getPrice() != null) existBook.setPrice(request.getPrice());
        if (request.getPublishDate() != null) existBook.setPublishDate(request.getPublishDate());

        if (request.getPublisherId() != null) {
            Long pid = request.getPublisherId();
            Publisher publisher = publisherRepository.findById(pid)
                    .orElseThrow(() -> new BusinessException(
                            "Publisher not found with id: " + pid, HttpStatus.NOT_FOUND));
            existBook.setPublisher(publisher);
        }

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

    @Transactional
    public BookDTO.Response patchBookDetail(Long id, BookDTO.BookDetailDTO request) {
        Book existBook = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id, HttpStatus.NOT_FOUND));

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

    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id, HttpStatus.NOT_FOUND));
        bookRepository.delete(book);
    }
}
