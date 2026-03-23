package expression;

public class TetrationCube extends AbstractUnaryOperation {
    public TetrationCube(MyExpression expression) {
        super(expression, -1);
    }

    @Override
    protected String operator() {
        return String.valueOf(Cube.CUBE);
    }

    @Override
    protected int operation(int num) {
        return MyMath.binPow(MyMath.binPow(num, num), num);
    }
}
