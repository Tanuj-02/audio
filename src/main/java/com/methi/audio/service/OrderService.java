package com.methi.audio.service;

import com.methi.audio.dto.BookSummaryResponse;
import com.methi.audio.dto.OrderRequest;
import com.methi.audio.dto.OrderResponse;
import com.methi.audio.entity.Book;
import com.methi.audio.entity.Order;
import com.methi.audio.entity.User;
import com.methi.audio.enums.OrderStatus;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.BookRepository;
import com.methi.audio.repository.OrderRepository;
import com.methi.audio.repository.UserRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public List<OrderResponse> getUserOrders() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username).orElseThrow(
                () -> new AppException("User not found", HttpStatus.NOT_FOUND)
        );

        return orderRepository.findAll().stream()
                .filter(order -> order.getUser().getId() == user.getId() && 
                        order.getStatus() == OrderStatus.COMPLETED)
                .map(this::mapToOrderResponse)
                .toList();
    }

    public @Nullable OrderResponse placeOrder(OrderRequest orderRequest) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(
                () -> new AppException("User not found", HttpStatus.NOT_FOUND)
        );

        List<Book> books = bookRepository.findAllById(orderRequest.getBookIds());

        double totalAmount = books.stream()
                .mapToDouble(Book::getPrice)
                .sum();

        Order order = new Order();

        order.setUser(user);
        order.setBooks(books);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.COMPLETED);

        Order savedOrder = orderRepository.save(order);

        return mapToOrderResponse(savedOrder);
    }

    private @Nullable OrderResponse mapToOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setOrderDate(order.getOrderDate());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());

        List<BookSummaryResponse> books =
                order.getBooks()
                        .stream()
                        .map(book ->
                                new BookSummaryResponse(
                                        book.getId(),
                                        book.getTitle(),
                                        book.getPrice()))
                        .toList();

        response.setBooks(books);

        return response;
    }
}
