package expression.exceptions;

import expression.*;

public class ExpressionParser implements expression.exceptions.TripleParser {
    public MyExpression parse(final String string) throws ParsingException {
        return parse(new StringSource(string));
    }

    private MyExpression parse(final CharSource source) throws ParsingException {
        return new MyExpressionParser(source).parse();
    }

    private static class MyExpressionParser extends BaseParser {

        public MyExpressionParser(final CharSource source) {
            super(source);
        }

        public MyExpression parse() throws ParsingException {
            final MyExpression result = parseExpression();
            if (eof()) {
                return result;
            }
            if (take(')')) {
                throw unexpectedParsingResultError("No opening parenthesis");
            }
            throw unexpectedParsingResultError("End of expression expected");
        }

        private MyExpression parseExpression() throws ParsingException {
            skipWhitespace();
            return parseOperation(3);
        }

        private MyExpression parseOperation(final int priority) throws ParsingException {
            skipWhitespace();
            if (priority == 0) {
                return parsePrim();
            }
            MyExpression result = parseOperation(priority - 1);
            while (true) {
                skipWhitespace();
                if (priority == 3) {
                    if (take('g')) {
                        expect("cd");
                        expect(test('-') || Character.isWhitespace(test()) || test('('));
                        result = new CheckedGcd(result, parseOperation(2));
                    } else if (take('l')) {
                        expect("cm");
                        expect(test('-') || Character.isWhitespace(test()) || test('('));
                        if (!test('-') && !Character.isWhitespace(test()) && !test('(')) {
                            throw unexpectedParsingResultError("Invalid arguments for gcd");
                        }
                        result = new CheckedLcm(result, parseOperation(2));
                    } else {
                        return result;
                    }
                } else if (priority == 2) {
                    if (take('+')) {
                        result = new CheckedAdd(result, parseOperation(1));
                    } else if (take('-')) {
                        result = new CheckedSubtract(result, parseOperation(1));
                    } else {
                        return result;
                    }
                } else {
                    if (take('*')) {
                        result = new CheckedMultiply(result, parseOperation(0));
                    } else if (take('/')) {
                        result = new CheckedDivide(result, parseOperation(0));
                    } else {
                        return result;
                    }
                }
            }
        }

        private MyExpression parsePrim() throws ParsingException {
            skipWhitespace();
            MyExpression result = parseInner();
            skipWhitespace();
            while (true) {
                if (take(Square.SQUARE)) {
                    result = new CheckedSquare(result);
                } else if (take(Cube.CUBE)) {
                    result = new CheckedCube(result);
                } else {
                    return result;
                }
                skipWhitespace();
            }
        }

        private MyExpression parseInner() throws ParsingException {
            if (take('(')) {
                final MyExpression result = parseExpression();
                skipWhitespace();
                expect(')');
                return result;
            } else if (isIdentifierStart(test())) {
                return parseVariable();
            } else if (take('-')) {
                return between('0', '9') ? parseConst(true) : new CheckedNegate(parsePrim());
            } else if (between('0', '9')) {
                return parseConst(false);
            } else if (take(Square.SQUARE)) {
                return new CheckedTetrationSquare(parsePrim());
            } else if (take(Cube.CUBE)) {
                return new CheckedTetrationCube(parsePrim());
            } else {
                throw unexpectedSymbolError("Expected '(', 'x', 'y', 'z', '-', or digit");
            }
        }

        private Variable parseVariable() throws ParsingException {
            String name = takeIdentifier();
            if (name.charAt(name.length() - 1) < 'x' || name.charAt(name.length() - 1) > 'z') {
                throw unexpectedParsingResultError("Invalid name of variable");
            }
            return new Variable(name);
        }

        private String takeIdentifier() {
            final StringBuilder sb = new StringBuilder();
            while (isIdentifierPart(test())) {
                sb.append(take());
            }
            return sb.toString();
        }

        private Const parseConst(final boolean isNegative) throws ParsingException {
            int val = takeInteger(isNegative);
            if (Character.isLetter(test())) {
                throw unexpectedParsingResultError("Numbers cannot contain letters");
            }
            skipWhitespace();
            if (between('0', '9')) {
                throw unexpectedParsingResultError("Spaces in numbers");
            }
            return new Const(val);
        }

        private int takeInteger(final boolean isNegative) throws ParsingException {
            final StringBuilder sb = new StringBuilder();
            if (isNegative) {
                sb.append('-');
            }
            while (between('0', '9')) {
                sb.append(take());
            }
            try {
                return Integer.parseInt(sb.toString());
            } catch (final NumberFormatException e) {
                throw unexpectedParsingResultError("Invalid integer: " + sb);
            }
        }

        private void skipWhitespace() {
            while (Character.isWhitespace(test())) {
                take();
            }
        }

        private boolean isIdentifierStart(final char c) {
            return !Character.isDigit(c) && isIdentifierPart(c);
        }

        private boolean isIdentifierPart(final char c) {
            return Character.isLetter(c) || Character.isDigit(c) || c == '_' || c == '$';
        }
    }
}
