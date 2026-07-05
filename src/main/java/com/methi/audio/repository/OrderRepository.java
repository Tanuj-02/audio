package com.methi.audio.repository;

import com.methi.audio.entity.Order;
import com.methi.audio.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    boolean existsByUserIdAndBooks_Id(Integer userId, Integer bookId);

    List<Order> findByUserIdAndStatus(Integer userId, OrderStatus status);
}
