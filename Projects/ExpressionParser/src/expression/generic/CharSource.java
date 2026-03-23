package expression.generic;

import expression.exceptions.UnexpectedParsingResultException;
import expression.exceptions.UnexpectedSymbolException;

public interface CharSource {
    boolean hasNext();

    char next();

    void undo(int count);

    UnexpectedParsingResultException unexpectedParsingResultError(String message);

    UnexpectedSymbolException unexpectedSymbolError(String message);
}
