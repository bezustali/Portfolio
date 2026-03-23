package expression;

public class Divide extends AbstractBinaryOperation {
    public Divide(final MyExpression left, final MyExpression right) {
        super(left, right, 1, false);
    }

    @Override
    protected String operator() {
        return "/";
    }

    @Override
    protected int operation(final int num1, final int num2) {
        return num1 / num2;
    }

    @Override
    protected double operation(final double num1, final double num2) {
        return num1 / num2;
    }
}
