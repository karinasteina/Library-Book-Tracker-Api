package bootcamp.hibernate_practical.service;

import bootcamp.hibernate_practical.dto.BookResponse;
import bootcamp.hibernate_practical.dto.CreateBookRequest;
import bootcamp.hibernate_practical.dto.UpdateBookRequest;
import bootcamp.hibernate_practical.entity.Book;
import bootcamp.hibernate_practical.exception.BookIsBorrowedException;
import bootcamp.hibernate_practical.exception.BookIsNullException;
import bootcamp.hibernate_practical.exception.BookNotFoundException;
import bootcamp.hibernate_practical.exception.BookWasNotBorrowedException;
import bootcamp.hibernate_practical.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public BookResponse createBook(CreateBookRequest request) {
        Book book = new Book(
                request.getTitle(),
                request.getAuthor(),
                request.getGenre(),
                request.getPublicationYear(),
                true
        );
        Book savedBook = bookRepository.save(book);
        return mapToResponse(savedBook);
    }

    public List<BookResponse> getAllBooks() {

        // Fetch all books from the repository
        List<Book> results = bookRepository.findAll();
        List<BookResponse> bookResponseDTOS = new ArrayList<>();

        // Convert each Book entity into BookResponse DTO
        for(Book book : results){
            bookResponseDTOS.add(mapToResponse(book));
        }

        return bookResponseDTOS;
    }

    public BookResponse getBookById(Long id) {
        // Find the book by its ID
        Optional<Book> book = bookRepository.findById(id);

        // Throw RuntimeException if not found
        if(book.isEmpty()){
            throw new BookNotFoundException("Book was not found");
        }

        Book foundBook = book.get();

        // Convert the entity to BookResponse
        return mapToResponse(foundBook);
    }

    public BookResponse updateBook(Long id, UpdateBookRequest request) {
        // Find existing book
        Optional<Book> book = bookRepository.findById(id);

        if(book.isEmpty()){
            throw new BookNotFoundException("Book was not found");
        }

        Book foundBook = book.get();

        // Update its fields
        foundBook.setAuthor(request.getAuthor());
        foundBook.setTitle(request.getTitle());
        foundBook.setGenre(request.getGenre());
        foundBook.setPublicationYear(request.getPublicationYear());
        foundBook.setAvailable(request.isAvailable());
        foundBook.setBorrowedStatus(request.isBorrowedStatus());

        // Save the updated entity
        bookRepository.save(foundBook);

        // Convert to BookResponse
        return mapToResponse(foundBook);
    }

    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    public List<BookResponse> findByAuthor(String author) {
        Optional<List<Book>> books = bookRepository.findAllByAuthor(author);

        if(books.isEmpty()){
            throw new BookNotFoundException("Books were not found");
        }

        List<BookResponse> response = new ArrayList<>();

        for(Book el : books.get()){
            response.add(mapToResponse(el));
        }

        return response;
    }

    public List<BookResponse> findAvailableBooks(){
        Optional<List<Book>> books = bookRepository.findAllByAvailableTrue();

        if(books.isEmpty()){
            throw new BookNotFoundException("Books were not found");
        }

        List<BookResponse> response = new ArrayList<>();

        for(Book el : books.get()){
            response.add(mapToResponse(el));
        }

        return response;
    }

    private BookResponse mapToResponse(Book book) {
        if(book == null){
            throw new BookIsNullException("Book is null");
        }

        return new BookResponse(book.getId(), book.getTitle(),
                book.getAuthor(), book.getGenre(), book.getPublicationYear(), book.isAvailable(), book.isBorrowedStatus());
    }

    public List<BookResponse> findBooksByTitle(String input){
        Optional<List<Book>> books = bookRepository.findAllByTitleContainingIgnoreCase(input);

        if(books.isEmpty()){
            throw new BookNotFoundException("Books were not found");
        }

        List<BookResponse> response = new ArrayList<>();

        for(Book el : books.get()){
            response.add(mapToResponse(el));
        }

        return response;
    }

    public String borrowBookById(long id){
        Optional<Book> book = bookRepository.findById(id);

        if(book.isEmpty()){
            throw new BookNotFoundException("Book was not found");
        }

        if(book.get().isBorrowedStatus()){
            throw new BookIsBorrowedException("Book is already borrowed");
        }

        Book foundBook = book.get();

        foundBook.setBorrowedStatus(true);

        bookRepository.save(foundBook);

        return "Book borrowed";
    }

    public String returnBookById(long id){
        Optional<Book> book = bookRepository.findById(id);

        if(book.isEmpty()){
            throw new BookNotFoundException("Book was not found");
        }

        if(!book.get().isBorrowedStatus()){
            throw new BookWasNotBorrowedException("Book was not borrowed!");
        }

        Book foundBook = book.get();

        foundBook.setBorrowedStatus(false);

        bookRepository.save(foundBook);

        return "Book returned";
    }
}
