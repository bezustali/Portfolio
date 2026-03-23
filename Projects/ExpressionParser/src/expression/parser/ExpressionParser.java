package expression.parser;

import expression.*;

public class ExpressionParser implements expression.parser.TripleParser {
    public MyExpression parse(final String string) {
        return parse(new StringSource(string));
    }

    private MyExpression parse(final CharSource source) {
        return new MyExpressionParser(source).parse();
    }

    private static class MyExpressionParser extends BaseParser {

        public MyExpressionParser(final CharSource source) {
            super(source);
        }

        public MyExpression parse() {
            final MyExpression result = parseExpression();
            if (eof()) {
                return result;
            }
            throw error("End of expression expected");
        }

        private MyExpression parseExpression() {
            skipWhitespace();
            return parseOperation(2);
        }

        private MyExpression parseOperation(final int priority) {
            skipWhitespace();
            if (priority == -1) {
                return parsePrim();
            }
            MyExpression result = parseOperation(priority - 1);
            while (true) {
                skipWhitespace();
                if (priority == 2) {
                    if (take('+')) {
                        result = new Add(result, parseOperation(1));
                    } else if (take('-')) {
                        result = new Subtract(result, parseOperation(1));
                    } else {
                        return result;
                    }
                } else if (priority == 1) {
                    if (take('*')) {
                        result = new Multiply(result, parseOperation(0));
                    } else if (take('/')) {
                        result = new Divide(result, parseOperation(0));
                    } else {
                        return result;
                    }
                } else {
                    if (take("**")) {
                        result = new Pow(result, parseOperation(-1));
                    } else if (take("//")) {
                        result = new Log(result, parseOperation(-1));
                    } else {
                        return result;
                    }
                }
            }
        }

        private MyExpression parsePrim() {
            skipWhitespace();
            MyExpression result = parseInner();
            skipWhitespace();
            while (true) {
                if (take(Square.SQUARE)) {
                    result = new Square(result);
                } else if (take(Cube.CUBE)) {
                    result = new Cube(result);
                } else {
                    return result;
                }
                skipWhitespace();
            }
        }

        private MyExpression parseInner() {
            if (take('(')) {
                final MyExpression result = parseExpression();
                skipWhitespace();
                expect(')');
                return result;
            } else if (isIdentifierStart(test())) {
                return parseVariable();
            } else if (take('-')) {
                return between('0', '9') ? parseConst(true) : parseNegate();
            } else if (between('0', '9')) {
                return parseConst(false);
            } else {
                throw error("Expected '(', 'x', 'y', 'z', '-', or digit");
            }
        }

        private MyExpression parseNegate() {
            skipWhitespace();
            return new Negate(parsePrim());
        }


        private Variable parseVariable() {
            String name = takeIdentifier();
            if (name.charAt(name.length() - 1) < 'x' || name.charAt(name.length() - 1) > 'z') {
                throw error("Invalid name of variable");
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

        private Const parseConst(final boolean isNegative) {
            final StringBuilder sb = new StringBuilder();
            if (isNegative) {
                sb.append('-');
            }
            while (between('0', '9')) {
                sb.append(take());
            }
            try {
                return new Const(Integer.parseInt(sb.toString()));
            } catch (final NumberFormatException e) {
                throw error("Invalid number: " + sb);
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
