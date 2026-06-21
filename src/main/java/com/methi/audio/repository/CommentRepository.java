package com.methi.audio.repository;

import com.methi.audio.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Integer> {

    List<Comment> findByBookIdAndParentCommentIsNull(Integer bookId);
}
