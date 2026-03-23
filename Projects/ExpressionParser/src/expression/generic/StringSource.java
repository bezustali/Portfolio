package expression.generic;

import expression.exceptions.UnexpectedParsingResultException;
import expression.exceptions.UnexpectedSymbolException;

public class StringSource implements CharSource {
    private final String data;
    private int pos;

    public StringSource(final String data) {
        this.data = data;
    }

    @Override
    public boolean hasNext() {
        return pos < data.length();
    }

    @Override
    public char next() {
        return data.charAt(pos++);
    }

    @Override
    public void undo(final int count) {
        pos -= count;
    }

    @Override
    public UnexpectedParsingResultException unexpectedParsingResultError(String message) {
        return new UnexpectedParsingResultException(pos + ": " + message);
    }

    @Override
    public UnexpectedSymbolException unexpectedSymbolError(String message) {
        return new UnexpectedSymbolException(pos + ": " + message);
    }
}
