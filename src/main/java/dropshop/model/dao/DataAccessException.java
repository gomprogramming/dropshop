// our own exception for when something goes wrong reading or writing the database
// it wraps the SQLException with a message that is easier to understand, so the rest of
// the program doesn't depend on sql errors
// Main catches it and shows a short clear message to the user
package dropshop.model.dao;

public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}