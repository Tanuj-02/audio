package com.methi.audio.repository;

import com.methi.audio.entity.Order;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    boolean existsByUserIdAndBooks_Id(Integer userId, Integer bookId);
}
