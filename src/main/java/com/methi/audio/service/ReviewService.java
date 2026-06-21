package com.methi.audio.service;

import com.methi.audio.dto.ReviewRequest;
import com.methi.audio.dto.ReviewResponse;
import com.methi.audio.entity.Book;
import com.methi.audio.entity.Review;
import com.methi.audio.entity.User;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.BookRepository;
import com.methi.audio.repository.OrderRepository;
import com.methi.audio.repository.ReviewRepository;
import com.methi.audio.repository.UserRepository;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository, OrderRepository orderRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public @Nullable ReviewResponse addReview(Integer bookId, @Valid ReviewRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username).orElseThrow(()->new AppException("user not found",HttpStatus.NOT_FOUND));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new AppException(
                                "Book not found",
                                HttpStatus.NOT_FOUND));

        boolean purchased =
                orderRepository.existsByUserIdAndBooks_Id(
                        user.getId(),
                        bookId);

        if (!purchased) {
            throw new AppException(
                    "You must purchase the book before reviewing it",
                    HttpStatus.FORBIDDEN);
        }

        if (reviewRepository.existsByUserIdAndBookId(
                user.getId(),
                bookId)) {

            throw new AppException(
                    "You have already reviewed this book",
                    HttpStatus.BAD_REQUEST);
        }

        Review review = new Review();

        review.setRating(request.getRating());
        review.setText(request.getText());
        review.setUser(user);
        review.setBook(book);

        Review savedReview = reviewRepository.save(review);

        updateBookAverageRating(book);

        return mapToResponse(savedReview);
    }


    private void updateBookAverageRating(Book book) {
        Double averageRating = reviewRepository.getAverageRating(book.getId());

        Long reviewCount = reviewRepository.countByBookId(book.getId());

        book.setAverageRating(averageRating != null ? averageRating : 0.0);
        book.setReviewCount(reviewCount != null ? reviewCount.intValue() : 0);

        bookRepository.save(book);
    }

    public @Nullable List<ReviewResponse> getReviewsByBook(Integer bookId) {
        return reviewRepository.findByBookId(bookId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ReviewResponse mapToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();

        response.setId(review.getId());
        response.setRating(review.getRating());
        response.setText(review.getText());
        response.setUsername(review.getUser().getUsername());

        return response;
    }
}
