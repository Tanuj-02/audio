package com.methi.audio.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthorWBooksResponse {
    private int id;
    private String name;
    private String about;
    private List<BookforAtuhorResponse> books;
}
