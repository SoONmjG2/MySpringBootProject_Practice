package com.rookies4.MySpringbootLab.service;

import com.rookies4.MySpringbootLab.controller.dto.BookDTO;
import com.rookies4.MySpringbootLab.controller.dto.PublisherDTO;
import com.rookies4.MySpringbootLab.entity.Publisher;
import com.rookies4.MySpringbootLab.repository.BookRepository;
import com.rookies4.MySpringbootLab.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublisherService {

    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;

    public List<PublisherDTO.SimpleResponse> getAllPublishers() {
        return publisherRepository.findAll().stream()
                .map(p -> PublisherDTO.SimpleResponse.fromEntityWithCount(
                        p,
                        bookRepository.countByPublisherId(p.getId())
                ))
                .collect(Collectors.toList());
    }


    public PublisherDTO.Response getPublisherById(Long id) {
        Publisher p = publisherRepository.findByIdWithBooks(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Publisher not found"));
        // fetch-join으로 books가 로딩되었으므로 DTO 변환 안전
        return PublisherDTO.Response.fromEntity(p);
    }


    public PublisherDTO.Response getPublisherByName(String name) {
        Publisher p = publisherRepository.findByName(name)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Publisher not found"));

        Long cnt = bookRepository.countByPublisherId(p.getId());
        List<BookDTO.SimpleResponse> books = bookRepository.findByPublisherId(p.getId()).stream()
                .map(BookDTO.SimpleResponse::fromEntity)
                .collect(Collectors.toList());

        return PublisherDTO.Response.builder()
                .id(p.getId())
                .name(p.getName())
                .establishedDate(p.getEstablishedDate())
                .address(p.getAddress())
                .bookCount(cnt)
                .books(books)
                .build();
    }


    @Transactional
    public PublisherDTO.Response createPublisher(PublisherDTO.Request request) {
        if (publisherRepository.existsByName(request.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Publisher name duplicated");
        }

        Publisher entity = Publisher.builder()
                .name(request.getName())
                .establishedDate(request.getEstablishedDate())
                .address(request.getAddress())
                .build();

        Publisher saved = publisherRepository.save(entity);
        return PublisherDTO.Response.builder()
                .id(saved.getId())
                .name(saved.getName())
                .establishedDate(saved.getEstablishedDate())
                .address(saved.getAddress())
                .bookCount(0L)
                .books(List.of())
                .build();
    }

    @Transactional
    public PublisherDTO.Response updatePublisher(Long id, PublisherDTO.Request request) {
        Publisher p = publisherRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Publisher not found"));

        String newName = request.getName();
        if (!p.getName().equals(newName) && publisherRepository.existsByName(newName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Publisher name duplicated");
        }

        p.setName(newName);
        p.setEstablishedDate(request.getEstablishedDate());
        p.setAddress(request.getAddress());

        Long cnt = bookRepository.countByPublisherId(p.getId());
        List<BookDTO.SimpleResponse> books = bookRepository.findByPublisherId(p.getId()).stream()
                .map(BookDTO.SimpleResponse::fromEntity)
                .collect(Collectors.toList());

        return PublisherDTO.Response.builder()
                .id(p.getId())
                .name(p.getName())
                .establishedDate(p.getEstablishedDate())
                .address(p.getAddress())
                .bookCount(cnt)
                .books(books)
                .build();
    }


    @Transactional
    public void deletePublisher(Long id) {
        Publisher p = publisherRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Publisher not found"));

        long cnt = bookRepository.countByPublisherId(p.getId());
        if (cnt > 0) {
            String msg = String.format("Cannot delete publisher with id: %d. It has %d books", id, cnt);
            throw new ResponseStatusException(HttpStatus.CONFLICT, msg);
        }
        publisherRepository.delete(p);
    }
}
