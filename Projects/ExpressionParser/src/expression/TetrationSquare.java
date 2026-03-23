package expression;

public class TetrationSquare extends AbstractUnaryOperation {
    public TetrationSquare(MyExpression expression) {
        super(expression, -1);
    }

    @Override
    protected String operator() {
        return String.valueOf(Square.SQUARE);
    }

    @Override
    protected int operation(int num) {
        return MyMath.binPow(num, num);
    }
}
