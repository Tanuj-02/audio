package com.methi.audio.controller;

import com.methi.audio.dto.AuthorResponse;
import com.methi.audio.dto.BookRequest;
import com.methi.audio.dto.BookResponse;
import com.methi.audio.entity.Book;
import com.methi.audio.service.bookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/book")
public class bookController {
    private final bookService bookService;

    public bookController(bookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping("/add")
    public BookResponse addBook(@RequestBody BookRequest bookRequest){
        return bookService.addBook(bookRequest);
    }

    @GetMapping("/all")
    public List<BookResponse> getAllBooks(){
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public BookResponse getById(@PathVariable int id){
        return bookService.getById(id);
    }

    @PutMapping("/{id}")
    public BookResponse updateBook(@PathVariable int id, @RequestBody BookRequest bookRequest){
        return bookService.updateBook(id, bookRequest);
    }

//    @GetMapping("/category/{catname}")
//    public List<BookResponse> getByCategory(@PathVariable String catname){
//        return bookService.getByCategory(catname);
//    }
}
