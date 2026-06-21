package com.methi.audio.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String about;

    @OneToMany(mappedBy = "author", orphanRemoval = true)
    private Set<Book> books = new LinkedHashSet<>();

}
