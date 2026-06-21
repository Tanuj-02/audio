package com.methi.audio.dto;

import com.methi.audio.entity.Author;
import com.methi.audio.entity.Comment;
import com.methi.audio.entity.Review;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookRequest {
    @NotNull
    private String title;
    @NotNull
    private String description;
    @NotNull
    private String imageURL;
    @NotNull
    private String audioURL;
    @NotNull
    private List<String> category;
    @NotNull
    private Double price;
    @NotNull
    private Boolean free;
    private Integer authorId;
    private AuthorRequest authorRequest;
}
