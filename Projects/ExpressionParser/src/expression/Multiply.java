package expression;

public class Multiply extends AbstractBinaryOperation {
    public Multiply(final MyExpression left, final MyExpression right) {
        super(left, right, 1, true);
    }

    @Override
    protected String operator() {
        return "*";
    }

    @Override
    protected int operation(int num1, int num2) {
        return num2 * num1;
    }

    @Override
    protected double operation(double num1, double num2) {
        return num2 * num1;
    }
}
