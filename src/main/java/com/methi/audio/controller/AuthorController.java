package com.methi.audio.controller;

import com.methi.audio.dto.AuthorRequest;
import com.methi.audio.dto.AuthorResponse;
import com.methi.audio.dto.AuthorWBooksResponse;
import com.methi.audio.service.AuthorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/author")
public class AuthorController {
    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @PostMapping("/add")
    public AuthorResponse addAuthor(@RequestBody AuthorRequest authorRequest){
        return authorService.addAuthor(authorRequest);
    }

    @GetMapping("/all")
    public List<AuthorResponse> getAllAuthors(){
        return authorService.getAllAuthors();
    }

    @GetMapping("/{id}")
    public AuthorWBooksResponse getById(@PathVariable int id){
        return authorService.getById(id);
    }

    @PutMapping("/{id}")
    public AuthorResponse updateAuthor(@PathVariable int id, @RequestBody AuthorRequest authorRequest){
        return authorService.updateAuthor(id, authorRequest);
    }
}
