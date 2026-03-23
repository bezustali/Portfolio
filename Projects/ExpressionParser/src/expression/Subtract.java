package expression;

public class Subtract extends AbstractBinaryOperation {
    public Subtract(final MyExpression left, final MyExpression right) {
        super(left, right, 2, false);
    }

    @Override
    protected String operator() {
        return "-";
    }

    @Override
    protected int operation(int num1, int num2) {
        return num1 - num2;
    }

    @Override
    protected double operation(double num1, double num2) {
        return num1 - num2;
    }
}
