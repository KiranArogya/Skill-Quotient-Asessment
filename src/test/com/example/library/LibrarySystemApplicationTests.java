package test.com.example.library;


import com.example.library.model.Book;
import com.example.library.model.Borrower;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BorrowerRepository;
import com.example.library.service.LibraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LibraryServiceTests {

    @Mock
    private BorrowerRepository borrowerRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private LibraryService libraryService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testRegisterBorrower() {
        Borrower borrower = new Borrower();
        borrower.setName("John Doe");
        borrower.setEmail("john@example.com");

        when(borrowerRepository.save(any(Borrower.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Borrower saved = libraryService.registerBorrower(borrower);

        assertNotNull(saved.getId());
        assertEquals("John Doe", saved.getName());
        assertEquals("john@example.com", saved.getEmail());
        verify(borrowerRepository, times(1)).save(borrower);
    }

    @Test
    public void testRegisterBook() {
        Book book = new Book();
        book.setIsbn("1234567890");
        book.setTitle("Sample Book");
        book.setAuthor("Some Author");

        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Book saved = libraryService.registerBook(book);

        assertNotNull(saved.getId());
        assertEquals("1234567890", saved.getIsbn());
        assertEquals("Sample Book", saved.getTitle());
        assertEquals("Some Author", saved.getAuthor());
        assertNull(saved.getBorrowedBy());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    public void testGetAllBooks() {
        Book book1 = new Book(UUID.randomUUID(), "isbn1", "title1", "author1", null);
        Book book2 = new Book(UUID.randomUUID(), "isbn2", "title2", "author2", null);

        when(bookRepository.findAll()).thenReturn(List.of(book1, book2));

        List<Book> books = libraryService.getAllBooks();

        assertEquals(2, books.size());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    public void testBorrowBook_Success() {
        UUID borrowerId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        Borrower borrower = new Borrower(borrowerId, "John Doe", "john@example.com");
        Book book = new Book(bookId, "isbn", "title", "author", null);

        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> libraryService.borrowBook(borrowerId, bookId));
        assertEquals(borrower, book.getBorrowedBy());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    public void testBorrowBook_AlreadyBorrowed() {
        UUID borrowerId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        Borrower borrower = new Borrower(borrowerId, "John Doe", "john@example.com");
        Borrower otherBorrower = new Borrower(UUID.randomUUID(), "Jane Smith", "jane@example.com");
        Book book = new Book(bookId, "isbn", "title", "author", otherBorrower);

        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            libraryService.borrowBook(borrowerId, bookId);
        });
        assertEquals("Book already borrowed.", exception.getMessage());
    }

    @Test
    public void testReturnBook_Success() {
        UUID borrowerId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        Borrower borrower = new Borrower(borrowerId, "John Doe", "john@example.com");
        Book book = new Book(bookId, "isbn", "title", "author", borrower);

        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> libraryService.returnBook(borrowerId, bookId));
        assertNull(book.getBorrowedBy());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    public void testReturnBook_NotBorrowedByBorrower() {
        UUID borrowerId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        Borrower borrower = new Borrower(borrowerId, "John Doe", "john@example.com");
        Borrower otherBorrower = new Borrower(UUID.randomUUID(), "Jane Smith", "jane@example.com");

        Book book = new Book(bookId, "isbn", "title", "author", otherBorrower);

        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            libraryService.returnBook(borrowerId, bookId);
        });
        assertEquals("This book was not borrowed by this borrower.", exception.getMessage());
    }
}
