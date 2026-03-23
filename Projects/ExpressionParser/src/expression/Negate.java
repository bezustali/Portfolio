package expression;

public class Negate extends AbstractUnaryOperation {
    public Negate(MyExpression expression) {
        super(expression, -1);
    }

    @Override
    public String toMiniString() {
        if (expression.getPriority() == -1) {
            return operator() + " " + expression.toMiniString();
        } else {
            return operator() + "(" + expression.toMiniString() + ")";
        }
    }

    @Override
    protected String operator() {
        return "-";
    }

    protected int operation(int num) {
        return -num;
    }
}
