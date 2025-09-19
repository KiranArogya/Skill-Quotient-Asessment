package com.example.library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    @Id
    private UUID id;

    @NotBlank(message = "ISBN is mandatory")
    @Column(nullable = false)
    private String isbn;

    @NotBlank(message = "Title is mandatory")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Author is mandatory")
    @Column(nullable = false)
    private String author;

    // Book can be borrowed by only one borrower at a time or null if available
    @ManyToOne
    @JoinColumn(name = "borrower_id")
    private Borrower borrowedBy;
}
