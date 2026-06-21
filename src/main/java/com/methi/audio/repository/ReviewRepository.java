package com.methi.audio.repository;

import com.methi.audio.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Arrays;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByBookId(Integer bookId);

    boolean existsByUserIdAndBookId(int id, Integer bookId);

    @Query("""
           SELECT AVG(r.rating)
           FROM Review r
           WHERE r.book.id = :bookId
           """)
    Double getAverageRating(Integer bookId);

    Long countByBookId(Integer bookId);
}
