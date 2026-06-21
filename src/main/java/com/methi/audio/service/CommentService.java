package com.methi.audio.service;

import com.methi.audio.dto.CommentRequest;
import com.methi.audio.dto.CommentResponse;
import com.methi.audio.dto.ReplyRequest;
import com.methi.audio.dto.ReplyResponse;
import com.methi.audio.entity.Book;
import com.methi.audio.entity.Comment;
import com.methi.audio.entity.User;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.BookRepository;
import com.methi.audio.repository.CommentRepository;
import com.methi.audio.repository.OrderRepository;
import com.methi.audio.repository.UserRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;

    public CommentService(OrderRepository orderRepository, BookRepository bookRepository, UserRepository userRepository, CommentRepository commentRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
    }


    public CommentResponse addComment(
            Integer bookId,
            CommentRequest request) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName();

        User user = userRepository.findByUsername(username).orElseThrow(
                ()->new AppException("User not found", HttpStatus.NOT_FOUND)
        );

        Book book = bookRepository.findById(bookId)
                .orElseThrow(
                        ()-> new AppException("Book not found", HttpStatus.NOT_FOUND)
                );

        boolean purchased =
                orderRepository.existsByUserIdAndBooks_Id(
                        user.getId(),
                        bookId);

        if (!purchased) {

            throw new AppException(
                    "You must purchase the book before commenting",
                    HttpStatus.FORBIDDEN);
        }

        Comment comment = new Comment();

        comment.setContent(request.getContent());
        comment.setBook(book);
        comment.setUser(user);

        Comment savedComment =
                commentRepository.save(comment);

        return mapToResponse(savedComment);
    }

    private CommentResponse mapToResponse(Comment savedComment) {
        CommentResponse commentResponse = new CommentResponse();
        commentResponse.setId(savedComment.getId());
        commentResponse.setContent(savedComment.getContent());
        commentResponse.setUsername(savedComment.getUser().getUsername());
        commentResponse.setCreatedAt(savedComment.getCreatedAt());

        List<ReplyResponse> replies = savedComment.getReplies()
                .stream().map(reply -> new ReplyResponse(
                        reply.getId(),
                        reply.getContent(),
                        reply.getUser().getUsername(),
                        reply.getCreatedAt()
                )).toList();

        commentResponse.setReplies(replies);

        return commentResponse;
    }

    public CommentResponse reply(
            Integer commentId,
            ReplyRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(
                ()->new AppException("User not found", HttpStatus.NOT_FOUND)
        );

        Comment parent =
                commentRepository.findById(commentId)
                        .orElseThrow(()->new AppException("Parent Comment not found", HttpStatus.NOT_FOUND));

        Comment reply = new Comment();

        reply.setContent(request.getContent());
        reply.setUser(user);
        reply.setBook(parent.getBook());
        reply.setParentComment(parent);

        Comment saved =
                commentRepository.save(reply);

        return mapToResponse(saved);
    }

    public List<CommentResponse> getCommentsByBook(Integer bookId) {

        List<Comment> comments =
                commentRepository.findByBookIdAndParentCommentIsNull(bookId);

        return comments.stream()
                .map(this::mapToResponse)
                .toList();
    }
}
