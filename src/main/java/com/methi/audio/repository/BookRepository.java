package com.methi.audio.repository;

import com.methi.audio.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book,Integer> {
//    List<Book> findByCategory(String catname);

//    List<Book> findAllByCategory(String catname);

    @Query("""
            SELECT DISTINCT b
            FROM Book b
            JOIN b.author a
            LEFT JOIN b.category c
            WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Book> searchBooks(String keyword, Pageable pageable);
}
