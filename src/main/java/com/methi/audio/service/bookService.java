package com.methi.audio.service;

import com.methi.audio.dto.BookRequest;
import com.methi.audio.dto.BookResponse;
import com.methi.audio.entity.Author;
import com.methi.audio.entity.Book;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.AuthorRepository;
import com.methi.audio.repository.BookRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class bookService {
    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;
    private final AuthorRepository authorRepository;

    public bookService(BookRepository bookRepository, ModelMapper modelMapper, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.modelMapper = modelMapper;
        this.authorRepository = authorRepository;
    }

    public BookResponse addBook(BookRequest bookRequest) {
        Author author;
        if(bookRequest.getAuthorId() != null){
            author = authorRepository.findById(bookRequest.getAuthorId()).orElseThrow(
                    () ->  new AppException("Author with id " + bookRequest.getAuthorId() + " notFound", HttpStatus.NOT_FOUND)
            );
        } else{
            author = modelMapper.map(bookRequest.getAuthorRequest(), Author.class);
            author = authorRepository.save(author);
        }

        Book book = new Book();

        book.setTitle(bookRequest.getTitle());
        book.setDescription(bookRequest.getDescription());
        book.setImageURL(bookRequest.getImageURL());
        book.setAudioURL(bookRequest.getAudioURL());
        book.setCategory(bookRequest.getCategory());
        book.setPrice(bookRequest.getPrice());
        book.setFree(bookRequest.getFree());

        book.setAuthor(author);

        book.setAverageRating(0.0);
        book.setReviewCount(0);

        Book savedBook = bookRepository.save(book);

        BookResponse bookResponse = modelMapper.map(savedBook, BookResponse.class);

        return bookResponse;
    }

    public List<BookResponse> getAllBooks() {
        // Step 1: Fetch all books from database
        List<Book> books = bookRepository.findAll();
        return books.stream()
                .map(book -> modelMapper.map(book, BookResponse.class))
                .toList();
    }

    public BookResponse getById(int id) {
        Book book = bookRepository.findById(id).orElseThrow(
                () -> new AppException("Book with id " + id + " notFound", HttpStatus.NOT_FOUND)
        );

        return modelMapper.map(book, BookResponse.class);
    }

    public BookResponse updateBook(int id, BookRequest bookRequest) {
        Book book = bookRepository.findById(id).orElseThrow(
                () -> new AppException("Book with id " + id + " notFound", HttpStatus.NOT_FOUND)
        );

        Author author = authorRepository.findById(bookRequest.getAuthorId()).orElseThrow(()->new AppException("Author with id " + bookRequest.getAuthorId() + " notFound", HttpStatus.NOT_FOUND));

        book.setTitle(bookRequest.getTitle());
        book.setDescription(bookRequest.getDescription());
        book.setCategory(bookRequest.getCategory());
        book.setImageURL(bookRequest.getImageURL());
        book.setAudioURL(bookRequest.getAudioURL());
        book.setPrice(bookRequest.getPrice());
        book.setFree(bookRequest.getFree());

        if(bookRequest.getAuthorId() == null){
            author.setName(bookRequest.getAuthorRequest().getName());
            author.setAbout(bookRequest.getAuthorRequest().getAbout());
        }

        book.setAuthor(author);

        Book updatedBook = bookRepository.save(book);
        return modelMapper.map(updatedBook, BookResponse.class);
    }

}
