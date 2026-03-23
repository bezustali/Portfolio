package expression;

public class Pow extends AbstractBinaryOperation {

    public Pow(MyExpression left, MyExpression right) {
        super(left, right, 0, false);
    }

    @Override
    protected String operator() {
        return "**";
    }

    @Override
    protected int operation(int num1, int num2) {
        return MyMath.binPow(num1, num2);
    }

    @Override
    protected double operation(double num1, double num2) {
        throw new UnsupportedOperationException("Pow does not support computations in double.");
    }
}
