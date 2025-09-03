package com.rookies4.MySpringbootLab.controller;

import com.rookies4.MySpringbootLab.controller.dto.BookDTO;
import com.rookies4.MySpringbootLab.controller.dto.PublisherDTO;
import com.rookies4.MySpringbootLab.service.BookService;          // ⬅︎ 추가
import com.rookies4.MySpringbootLab.service.PublisherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/publishers")
public class PublisherController {

    private final PublisherService publisherService;
    private final BookService bookService;                       // ⬅︎ 추가

    @GetMapping
    public ResponseEntity<List<PublisherDTO.SimpleResponse>> getAll() {
        return ResponseEntity.ok(publisherService.getAllPublishers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PublisherDTO.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(publisherService.getPublisherById(id));
    }

    // ✅ 1.3: 이름으로 조회 (쿼리스트링 버전은 유지해도 됨)
    @GetMapping("/name/{name}")
    public ResponseEntity<PublisherDTO.Response> getByNamePath(@PathVariable String name) {
        return ResponseEntity.ok(publisherService.getPublisherByName(name));
    }

    @GetMapping("/search")
    public ResponseEntity<PublisherDTO.Response> getByName(@RequestParam String name) {
        return ResponseEntity.ok(publisherService.getPublisherByName(name));
    }

    // ✅ 1.4: 출판사별 도서 목록
    @GetMapping("/{id}/books")
    public ResponseEntity<List<BookDTO.Response>> getBooksByPublisher(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBooksByPublisherId(id));
    }

    @PostMapping
    public ResponseEntity<PublisherDTO.Response> create(@RequestBody /*@Valid*/ PublisherDTO.Request req) {
        return ResponseEntity.ok(publisherService.createPublisher(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PublisherDTO.Response> update(@PathVariable Long id, @RequestBody /*@Valid*/ PublisherDTO.Request req) {
        return ResponseEntity.ok(publisherService.updatePublisher(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        publisherService.deletePublisher(id);
        return ResponseEntity.noContent().build();
    }
}
