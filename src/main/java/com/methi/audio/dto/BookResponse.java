package com.methi.audio.dto;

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
public class BookResponse {
    private int id;
    private String title;
    private String description;
    private String imageURL;
    private String audioURL;
    private List<String> category;
    private Double averageRating;
    private Double price;
    private boolean free;
    private LocalDateTime createdAt;
    private AuthorResponse author;
}
