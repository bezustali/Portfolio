package expression;

public class Log extends AbstractBinaryOperation {
    public Log(MyExpression left, MyExpression right) {
        super(left, right, 0, false);
    }

    @Override
    protected String operator() {
        return "//";
    }

    @Override
    protected int operation(int num1, int num2) {
        return MyMath.log(num1, num2);
    }


    @Override
    protected double operation(double num1, double num2) {
        throw new UnsupportedOperationException("Log does not support computations in double.");
    }
}
