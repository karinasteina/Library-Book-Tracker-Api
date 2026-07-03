package bootcamp.hibernate_practical.exception;

public class BookWasNotBorrowedException extends RuntimeException {
    public BookWasNotBorrowedException(String message) {
        super(message);
    }
}
