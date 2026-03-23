package expression.exceptions;

public interface CharSource {
    boolean hasNext();

    char next();

    void undo(int count);

    UnexpectedParsingResultException unexpectedParsingResultError(String message);

    UnexpectedSymbolException unexpectedSymbolError(String message);
}
