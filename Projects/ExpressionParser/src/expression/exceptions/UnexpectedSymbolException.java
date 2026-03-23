package expression.exceptions;

public class UnexpectedSymbolException extends ParsingException {
    public UnexpectedSymbolException(String message) {
        super(message);
    }
}
