package expression.exceptions;

public class BaseParser {
    private static final char END = '\0';
    private final CharSource source;
    private char ch = 0xffff;

    protected BaseParser(final CharSource source) {
        this.source = source;
        take();
    }

    protected char take() {
        final char result = ch;
        ch = source.hasNext() ? source.next() : END;
        return result;
    }

    protected char test() {
        return ch;
    }

    protected boolean test(final char expected) {
        return ch == expected;
    }

    protected boolean take(final char expected) {
        if (test(expected)) {
            take();
            return true;
        }
        return false;
    }

    protected boolean take(final String expected) {
        for (int i = 0; i < expected.length(); i++) {
            if (!take(expected.charAt(i))) {
                undo(i);
                return false;
            }
        }
        return true;
    }

    protected void expect(final boolean c) throws UnexpectedParsingResultException {
        if (!c) {
            throw unexpectedParsingResultError("invalid arguments");
        }
    }

    protected void expect(final char expected) throws ParsingException {
        if (!take(expected)) {
            throw unexpectedParsingResultError("Expected '" + expected + "', found '" + printChar(ch) + "'");
        }
    }

    protected void expect(final String value) throws ParsingException {
        for (final char c : value.toCharArray()) {
            expect(c);
        }
    }

    protected boolean eof() {
        return take(END);
    }

    protected UnexpectedParsingResultException unexpectedParsingResultError(final String message) {
        return source.unexpectedParsingResultError(message);
    }

    protected UnexpectedSymbolException unexpectedSymbolError(final String message) {
        return source.unexpectedSymbolError(message);
    }

    protected boolean between(final char from, final char to) {
        return from <= ch && ch <= to;
    }

    private void undo(final int count) {
        if (count != 0) {
            source.undo(count + 1);
            take();
        }
    }

    private String printChar(final char ch) {
        return ch == END ? "EOF" : String.valueOf(ch);
    }
}
