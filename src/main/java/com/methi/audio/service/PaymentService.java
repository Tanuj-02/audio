package com.methi.audio.service;

import com.methi.audio.dto.CreatePaymentRequest;
import com.methi.audio.dto.PaymentOrderResponse;
import com.methi.audio.dto.PaymentVerificationRequest;
import com.methi.audio.entity.Book;
import com.methi.audio.entity.Order;
import com.methi.audio.entity.Payment;
import com.methi.audio.entity.User;
import com.methi.audio.enums.OrderStatus;
import com.methi.audio.enums.PaymentStatus;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.BookRepository;
import com.methi.audio.repository.OrderRepository;
import com.methi.audio.repository.PaymentRepository;
import com.methi.audio.repository.UserRepository;
import com.razorpay.RazorpayClient;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.List;

@Service
public class PaymentService {
    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            BookRepository bookRepository,
            UserRepository userRepository,
            EmailService emailService,
            @Value("${razorpay.key.id}") String keyId,
            @Value("${razorpay.key.secret}") String keySecret
    ) throws Exception {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.keyId = keyId;
        this.keySecret = keySecret;
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
    }

    public PaymentOrderResponse createPaymentOrder(CreatePaymentRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

            List<Book> books = bookRepository.findAllById(request.getBookIds());

            if (books.isEmpty()) {
                throw new AppException("No books found", HttpStatus.BAD_REQUEST);
            }
            double totalAmount = books.stream()
                    .mapToDouble(Book::getPrice)
                    .sum();

            com.methi.audio.entity.Order order = new com.methi.audio.entity.Order();
            order.setUser(user);
            order.setBooks(books);
            order.setTotalAmount(totalAmount);
            order.setStatus(OrderStatus.PENDING);

            com.methi.audio.entity.Order savedOrder = orderRepository.save(order);
            JSONObject razorpayOrderRequest = new JSONObject();
            razorpayOrderRequest.put("amount", (int) (totalAmount * 100));
            razorpayOrderRequest.put("currency", "INR");
            razorpayOrderRequest.put("receipt", "order_" + savedOrder.getId());
            com.razorpay.Order razorpayOrder = razorpayClient.orders.create(razorpayOrderRequest);
            String razorpayOrderId = razorpayOrder.get("id");

            Payment payment = new Payment();
            payment.setRazorpayOrderId(razorpayOrderId);
            payment.setAmount(totalAmount);
            payment.setStatus(PaymentStatus.PENDING);
            payment.setOrder(savedOrder);

            paymentRepository.save(payment);

            PaymentOrderResponse response = new PaymentOrderResponse();
            response.setRazorpayOrderId(razorpayOrderId);
            response.setAmount((int) (totalAmount * 100));
            response.setCurrency("INR");
            response.setKeyId(keyId);

            return response;

        } catch (Exception e) {
            throw new AppException("Failed to create payment order: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void verifyPayment(PaymentVerificationRequest request) {
        try {
            Payment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                    .orElseThrow(() -> new AppException("Payment not found", HttpStatus.NOT_FOUND));
            if (!verifyRazorpaySignature(
                    request.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    request.getRazorpaySignature()
            )) {
                throw new AppException("Invalid payment signature", HttpStatus.BAD_REQUEST);
            }

            payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
            payment.setStatus(PaymentStatus.SUCCESS);

            Payment savedPayment = paymentRepository.save(payment);

            com.methi.audio.entity.Order order = savedPayment.getOrder();
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);

            User user = order.getUser();
            String bookTitles = String.join(", ",
                    order.getBooks().stream()
                            .map(Book::getTitle)
                            .toList()
            );

            emailService.sendPurchaseConfirmation(
                    user.getEmail(),
                    user.getName(),
                    bookTitles,
                    order.getTotalAmount(),
                    String.valueOf(order.getId())
            );

        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Failed to verify payment: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private boolean verifyRazorpaySignature(String orderId, String paymentId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(), "HmacSHA256"));
            byte[] hash = mac.doFinal(payload.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString().equals(signature);

        } catch (Exception e) {
            throw new AppException("Signature verification failed: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}




