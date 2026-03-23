package expression.exceptions;

public class ValueOutOfRangeException extends CalculatingException {
    public ValueOutOfRangeException(String message) {
        super(message + " is integer out of range");
    }
}
