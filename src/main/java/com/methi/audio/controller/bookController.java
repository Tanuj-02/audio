package com.methi.audio.controller;

import com.methi.audio.dto.AuthorResponse;
import com.methi.audio.dto.BookRequest;
import com.methi.audio.dto.BookResponse;
import com.methi.audio.entity.Book;
import com.methi.audio.service.bookService;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/book")
public class bookController {
    private final bookService bookService;
    private final ObjectMapper objectMapper;

    public bookController(bookService bookService, ObjectMapper objectMapper) {
        this.bookService = bookService;
        this.objectMapper = objectMapper;
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BookResponse> createBook(
            @RequestPart("bookRequest") String json,
            @RequestPart MultipartFile image,
            @RequestPart MultipartFile audio) throws IOException {

        BookRequest bookRequest =
                objectMapper.readValue(json, BookRequest.class);

        return ResponseEntity.ok(
                bookService.createBook(bookRequest, image, audio));
    }

    @GetMapping("/all")
    public List<BookResponse> getAllBooks(){
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public BookResponse getById(@PathVariable int id){
        return bookService.getById(id);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable int id,
            @RequestPart("bookRequest") String json,
            @RequestPart(required = false) MultipartFile image,
            @RequestPart(required = false) MultipartFile audio) throws IOException {

        BookRequest bookRequest =
                objectMapper.readValue(json, BookRequest.class);

        return ResponseEntity.ok(
                bookService.updateBook(id, bookRequest, image, audio));
    }

    @GetMapping
    public ResponseEntity<Page<BookResponse>> getBooks(

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "title")
            String sortBy) {

        return ResponseEntity.ok(
                bookService.getBooks(
                        search,
                        page,
                        size,
                        sortBy));
    }
}
