package expression;

public class Square extends AbstractUnaryOperation {
    public static char SQUARE = '²';

    public Square(MyExpression expression) {
        super(expression, -1);
    }

    @Override
    public String toString() {
        return "(" + expression.toString() + ")" + SQUARE;
    }

    @Override
    public String toMiniString() {
        if (expression.getPriority() == -1 && !(expression instanceof Negate)) {
            return expression.toMiniString() + SQUARE;
        } else {
            return "(" + expression.toMiniString() + ")" + SQUARE;
        }
    }

    @Override
    protected String operator() {
        return String.valueOf(Square.SQUARE);
    }

    @Override
    protected int operation(int num) {
        return num * num;
    }
}
