package com.methi.audio.repository;

import com.methi.audio.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book,Integer> {
//    List<Book> findByCategory(String catname);

//    List<Book> findAllByCategory(String catname);
}
