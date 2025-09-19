package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Borrower;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BorrowerRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class LibraryService {

    private final BorrowerRepository borrowerRepository;
    private final BookRepository bookRepository;

    public LibraryService(BorrowerRepository borrowerRepository, BookRepository bookRepository) {
        this.borrowerRepository = borrowerRepository;
        this.bookRepository = bookRepository;
    }

    public Borrower registerBorrower(Borrower borrower) {
        // Assign UUID
        borrower.setId(UUID.randomUUID());
        return borrowerRepository.save(borrower);
    }

    public Book registerBook(Book book) {
        // Validate ISBN uniqueness could be enforced at business logic or DB level if needed

        // Assign UUID
        book.setId(UUID.randomUUID());
        book.setBorrowedBy(null);
        return bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Transactional
    public void borrowBook(UUID borrowerId, UUID bookId) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found: " + borrowerId));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        if (book.getBorrowedBy() != null) {
            throw new IllegalStateException("Book already borrowed.");
        }

        book.setBorrowedBy(borrower);
        bookRepository.save(book);
    }

    @Transactional
    public void returnBook(UUID borrowerId, UUID bookId) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found: " + borrowerId));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        if (!borrower.equals(book.getBorrowedBy())) {
            throw new IllegalStateException("This book was not borrowed by this borrower.");
        }

        book.setBorrowedBy(null);
        bookRepository.save(book);
    }
}
