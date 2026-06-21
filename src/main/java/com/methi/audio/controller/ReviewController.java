package com.methi.audio.controller;

import com.methi.audio.dto.ReviewRequest;
import com.methi.audio.dto.ReviewResponse;
import com.methi.audio.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/review")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/book/{bookId}")
    public ResponseEntity<ReviewResponse> addReview(
            @PathVariable Integer bookId,
            @RequestBody @Valid ReviewRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addReview(bookId, request));
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<ReviewResponse>>
    getReviewsByBook(@PathVariable Integer bookId) {

        return ResponseEntity.ok(
                reviewService.getReviewsByBook(bookId));
    }
}
