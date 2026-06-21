package com.methi.audio.service;

import com.methi.audio.dto.AuthorRequest;
import com.methi.audio.dto.AuthorResponse;
import com.methi.audio.dto.AuthorWBooksResponse;
import com.methi.audio.dto.BookforAtuhorResponse;
import com.methi.audio.entity.Author;
import com.methi.audio.entity.Book;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.AuthorRepository;
import com.methi.audio.repository.BookRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthorService {
    private final AuthorRepository authorRepository;
    private final ModelMapper modelMapper;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository authorRepository, ModelMapper modelMapper, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.modelMapper = modelMapper;
        this.bookRepository = bookRepository;
    }

    public AuthorResponse addAuthor(AuthorRequest authorRequest) {
        Author author = modelMapper.map(authorRequest, Author.class);

        authorRepository.save(author);

        return modelMapper.map(author, AuthorResponse.class);
    }

    public List<AuthorResponse> getAllAuthors() {
        List<Author> authors = authorRepository.findAll();

        return authors.stream()
                .map(author -> modelMapper.map(author, AuthorResponse.class))
                .toList();
    }

    public AuthorWBooksResponse getById(int id) {
        Author author = authorRepository.findById(id).orElseThrow(
                () -> new AppException("Author with id " + id + " not found" , HttpStatus.NOT_FOUND)
        );

        List<BookforAtuhorResponse> bookforAtuhorResponses = author.getBooks().stream()
                .map(book -> modelMapper.map(book, BookforAtuhorResponse.class)).toList();

        AuthorWBooksResponse authorWBooksResponse = modelMapper.map(author, AuthorWBooksResponse.class);
        authorWBooksResponse.setBooks(bookforAtuhorResponses);

        return authorWBooksResponse;
    }

    public AuthorResponse updateAuthor(int id, AuthorRequest authorRequest) {
        Author author = authorRepository.findById(id).orElseThrow(
                () -> new AppException("Author with id " + id + " not found" , HttpStatus.NOT_FOUND)
        );

        author.setName(authorRequest.getName());
        author.setAbout(authorRequest.getAbout());

        authorRepository.save(author);

        return modelMapper.map(author, AuthorResponse.class);
    }
}
