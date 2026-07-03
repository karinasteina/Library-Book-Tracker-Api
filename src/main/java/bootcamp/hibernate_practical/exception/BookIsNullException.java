package bootcamp.hibernate_practical.exception;

public class BookIsNullException extends RuntimeException {
    public BookIsNullException(String message) {
        super(message);
    }
}
