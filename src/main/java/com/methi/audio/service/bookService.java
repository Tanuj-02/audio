package com.methi.audio.service;

import com.methi.audio.dto.BookRequest;
import com.methi.audio.dto.BookResponse;
import com.methi.audio.entity.Author;
import com.methi.audio.entity.Book;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.AuthorRepository;
import com.methi.audio.repository.BookRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class bookService {
    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;
    private final AuthorRepository authorRepository;
    private final S3Service s3Service;

    public bookService(BookRepository bookRepository, ModelMapper modelMapper, AuthorRepository authorRepository, S3Service s3Service) {
        this.bookRepository = bookRepository;
        this.modelMapper = modelMapper;
        this.authorRepository = authorRepository;
        this.s3Service = s3Service;
    }

    public BookResponse createBook(BookRequest bookRequest, MultipartFile image, MultipartFile audio) throws IOException {

        Author author;

        if (bookRequest.getAuthorId() != null) {

            author = authorRepository.findById(bookRequest.getAuthorId())
                    .orElseThrow(() ->
                            new AppException(
                                    "Author with id " + bookRequest.getAuthorId() + " notFound",
                                    HttpStatus.NOT_FOUND));

        } else {

            author = modelMapper.map(
                    bookRequest.getAuthorRequest(),
                    Author.class
            );

            author = authorRepository.save(author);
        }

        String imageKey = s3Service.uploadImage(image);
        String audioKey = s3Service.uploadAudio(audio);

        Book book = new Book();
        book.setTitle(bookRequest.getTitle());
        book.setDescription(bookRequest.getDescription());
        book.setImageURL(imageKey);
        book.setAudioURL(audioKey);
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
        BookResponse response =
                modelMapper.map(book, BookResponse.class);
        response.setImageURL(
                s3Service.getFileUrl(
                        book.getImageURL()
                )
        );

        response.setAudioURL(
                s3Service.getFileUrl(
                        book.getAudioURL()
                )
        );
        return response;
    }

    public BookResponse updateBook(int id, BookRequest bookRequest, MultipartFile image, MultipartFile audio) throws IOException {

        Book book = bookRepository.findById(id)
                .orElseThrow(() ->
                        new AppException(
                                "Book with id " + id + " notFound",
                                HttpStatus.NOT_FOUND));

        Author author;

        if (bookRequest.getAuthorId() != null) {

            author = authorRepository.findById(bookRequest.getAuthorId())
                    .orElseThrow(() ->
                            new AppException(
                                    "Author with id " +
                                            bookRequest.getAuthorId() +
                                            " notFound",
                                    HttpStatus.NOT_FOUND));

        } else {

            author = book.getAuthor();

            author.setName(bookRequest.getAuthorRequest().getName());
            author.setAbout(bookRequest.getAuthorRequest().getAbout());
        }

        book.setTitle(bookRequest.getTitle());
        book.setDescription(bookRequest.getDescription());
        book.setCategory(bookRequest.getCategory());
        book.setPrice(bookRequest.getPrice());
        book.setFree(bookRequest.getFree());

        if (image != null && !image.isEmpty()) {
            s3Service.deleteFile(book.getImageURL());

            String imageKey = s3Service.uploadImage(image);

            book.setImageURL(imageKey);
        }

        if (audio != null && !audio.isEmpty()) {
            s3Service.deleteFile(book.getAudioURL());

            String audioKey = s3Service.uploadAudio(audio);

            book.setAudioURL(audioKey);
        }

        book.setAuthor(author);

        Book updatedBook = bookRepository.save(book);

        return modelMapper.map(updatedBook, BookResponse.class);
    }

    public Page<BookResponse> getBooks(
            String search,
            int page,
            int size,
            String sortBy) {

        Pageable pageable =
                PageRequest.of(page, size, Sort.by(sortBy));

        Page<Book> books;

        if(search == null || search.isBlank()) {
            books = bookRepository.findAll(pageable);
        }
        else {
            books = bookRepository.searchBooks(search, pageable);
        }

        return books.map(book ->
                modelMapper.map(book, BookResponse.class));
    }
}
