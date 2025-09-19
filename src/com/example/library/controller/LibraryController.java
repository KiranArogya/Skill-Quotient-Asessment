package com.example.library.controller;

import com.example.library.dto.BookRequest;
import com.example.library.dto.BorrowReturnRequest;
import com.example.library.dto.BorrowerRequest;
import com.example.library.model.Book;
import com.example.library.model.Borrower;
import com.example.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @PostMapping("/borrowers")
    public ResponseEntity<Borrower> registerBorrower(@Valid @RequestBody BorrowerRequest request) {
        Borrower borrower = new Borrower();
        borrower.setName(request.getName());
        borrower.setEmail(request.getEmail());
        Borrower saved = libraryService.registerBorrower(borrower);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PostMapping("/books")
    public ResponseEntity<Book> registerBook(@Valid @RequestBody BookRequest request) {
        Book book = new Book();
        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        Book saved = libraryService.registerBook(book);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/books")
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(libraryService.getAllBooks());
    }

    @PostMapping("/borrowers/{borrowerId}/borrow")
    public ResponseEntity<String> borrowBook(@PathVariable UUID borrowerId,
                                             @Valid @RequestBody BorrowReturnRequest request) {
        libraryService.borrowBook(borrowerId, request.getBookId());
        return ResponseEntity.ok("Book borrowed successfully.");
    }

    @PostMapping("/borrowers/{borrowerId}/return")
    public ResponseEntity<String> returnBook(@PathVariable UUID borrowerId,
                                             @Valid @RequestBody BorrowReturnRequest request) {
        libraryService.returnBook(borrowerId, request.getBookId());
        return ResponseEntity.ok("Book returned successfully.");
    }
}

