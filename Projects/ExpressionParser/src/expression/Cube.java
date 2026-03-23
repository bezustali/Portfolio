package expression;

public class Cube extends AbstractUnaryOperation {
    public static char CUBE = '³';

    public Cube(MyExpression expression) {
        super(expression, -1);
    }

    @Override
    public String toString() {
        return "(" + expression.toString() + ")" + CUBE;
    }

    @Override
    public String toMiniString() {
        if (expression.getPriority() == -1 && !(expression instanceof Negate)) {
            return expression.toMiniString() + CUBE;
        } else {
            return "(" + expression.toMiniString() + ")" + CUBE;
        }
    }

    @Override
    protected String operator() {
        return String.valueOf(Cube.CUBE);
    }

    @Override
    protected int operation(int num) {
        return num * num * num;
    }
}
