package com.methi.audio.dto;

import com.methi.audio.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Integer id;

    private LocalDateTime orderDate;

    private Double totalAmount;

    private OrderStatus status;

    private List<BookSummaryResponse> books;

}
