package expression.generic;

import expression.exceptions.ParsingException;
import expression.exceptions.UnexpectedParsingResultException;

public class ExpressionParser {
    public <E> MyExpression parse(final String string, final Generic<E> generic) throws ParsingException {
        return parse(new StringSource(string), generic);
    }

    private <E> MyExpression parse(final CharSource source, final Generic<E> generic) throws ParsingException {
        return new MyExpressionParser<E>(source, generic).parse();
    }

    private static class MyExpressionParser<E> extends BaseParser {
        private final Generic<E> generic;

        public MyExpressionParser(final CharSource source, final Generic<E> generic) {
            super(source);
            this.generic = generic;
        }

        public MyExpression parse() throws ParsingException {
            final MyExpression result = parseExpression();
            if (eof()) {
                return result;
            }
            if (take(')') || take(']') || take('}')) {
                throw unexpectedParsingResultError("No opening parenthesis");
            }
            throw unexpectedParsingResultError("End of expression expected");
        }

        private MyExpression parseExpression() throws ParsingException {
            skipWhitespace();
            return parseOperation(2);
        }

        private MyExpression parseOperation(final int priority) throws ParsingException {
            skipWhitespace();
            if (priority == -1) {
                return parsePrim();
            }
            MyExpression result = parseOperation(priority - 1);
            while (true) {
                skipWhitespace();
                if (priority == 2) {
                    if (take('+')) {
                        result = new GenericAdd(result, parseOperation(1));
                    } else if (take('-')) {
                        result = new GenericSubtract(result, parseOperation(1));
                    } else {
                        return result;
                    }
                } else if (priority == 1) {
                    if (take('*')) {
                        result = new GenericMultiply(result, parseOperation(0));
                    } else if (take('/')) {
                        result = new GenericDivide(result, parseOperation(0));
                    } else {
                        return result;
                    }
                } else {
                    if (take('m')) {
                        expect("od");
                        result = new GenericMod(result, parseOperation(-1));
                    } else {
                        return result;
                    }
                }
            }
        }

        private MyExpression parsePrim() throws ParsingException {
            skipWhitespace();
            return parseInner();
        }

        private MyExpression parseInner() throws ParsingException {
            if (test('(') || test('[') || test('{')) {
                char open = take();
                final MyExpression result = parseExpression();
                skipWhitespace();
                if (open == '(') {
                    expect(')');
                } else if (open == '[') {
                    expect(']');
                } else {
                    expect('}');
                }
                return result;
            } else if (take('a')) {
                expect("bs");
                return new GenericAbs(parsePrim());
            } else if (take('s')) {
                expect("quare");
                return new GenericSquare(parsePrim());
            } else if (between('x', 'z')) {
                return parseVariable();
            } else if (take('-')) {
                return between('0', '9') ? parseConst(true) : new GenericNegate(parsePrim());
            } else if (between('0', '9')) {
                return parseConst(false);
            } else {
                throw unexpectedSymbolError("Expected '(', 'x', 'y', 'z', '-', or digit");
            }
        }

        private GenericVariable parseVariable()  {
            return new GenericVariable(String.valueOf(take()));
        }

        private GenericConst<E> parseConst(final boolean isNegative) throws ParsingException {
            E val = takeNumber(isNegative);
            if (Character.isLetter(test())) {
                throw unexpectedParsingResultError("Numbers cannot contain letters");
            }
            skipWhitespace();
            if (between('0', '9')) {
                throw unexpectedParsingResultError("Spaces in numbers");
            }
            return new GenericConst<E>(val);
        }

        private E takeNumber(final boolean isNegative) throws ParsingException {
            return generic.parse(this, isNegative);
        }

        private void skipWhitespace() {
            while (Character.isWhitespace(test())) {
                take();
            }
        }
    }
}
