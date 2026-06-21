package com.methi.audio.controller;

import com.methi.audio.dto.CommentRequest;
import com.methi.audio.dto.CommentResponse;
import com.methi.audio.dto.ReplyRequest;
import com.methi.audio.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // Add comment to a book
    @PostMapping("/book/{bookId}")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Integer bookId,
            @RequestBody CommentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.addComment(bookId, request));
    }

    // Reply to a comment
    @PostMapping("/{commentId}/reply")
    public ResponseEntity<CommentResponse> reply(
            @PathVariable Integer commentId,
            @RequestBody ReplyRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.reply(commentId, request));
    }

    // Get all comments of a book
    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<CommentResponse>> getCommentsByBook(
            @PathVariable Integer bookId) {

        return ResponseEntity.ok(
                commentService.getCommentsByBook(bookId));
    }

}
