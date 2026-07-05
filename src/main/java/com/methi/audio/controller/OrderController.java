package com.methi.audio.controller;

import com.methi.audio.dto.*;
import com.methi.audio.repository.OrderRepository;
import com.methi.audio.service.OrderService;
import com.methi.audio.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;
    private final PaymentService paymentService;

    public OrderController(OrderService orderService, PaymentService paymentService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
    }

    @PostMapping("/place")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest){
        return ResponseEntity.ok(orderService.placeOrder(orderRequest));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponse>> getUserOrders(){
        return ResponseEntity.ok(orderService.getUserOrders());
    }

    @PostMapping("/create-payment")
    public ResponseEntity<PaymentOrderResponse> createPayment(@RequestBody CreatePaymentRequest request){
        return ResponseEntity.ok(paymentService.createPaymentOrder(request));
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<String> verifyPayment(@RequestBody PaymentVerificationRequest request){
        paymentService.verifyPayment(request);
        return ResponseEntity.ok("Payment verified successfully");
    }
}


