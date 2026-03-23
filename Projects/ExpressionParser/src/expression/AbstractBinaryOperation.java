package expression;

import java.util.Map;
import java.util.Objects;

public abstract class AbstractBinaryOperation implements MyExpression {
    protected final MyExpression left, right;
    private final int priority;
    protected boolean operationIsAssociative;

    public AbstractBinaryOperation(final MyExpression left, final MyExpression right, final int priority, final boolean operationIsAssociative) {
        this.left = left;
        this.right = right;
        this.priority = priority;
        this.operationIsAssociative = operationIsAssociative;
    }

    @Override
    public String toString() {
        return "(" + left.toString() + " " + operator() + " " + right.toString() + ")";
    }

    @Override
    public String toMiniString() {
        StringBuilder sb = new StringBuilder();
        if (getPriority() < left.getPriority()) {
            sb.append("(").append(left.toMiniString()).append(")");
        } else {
            sb.append(left.toMiniString());
        }

        sb.append(" ").append(operator()).append(" ");

        if (getPriority() < right.getPriority()
                || ((right instanceof Divide || !operationIsAssociative) && getPriority() == right.getPriority())) {
            sb.append("(").append(right.toMiniString()).append(")");
        } else {
            sb.append(right.toMiniString());
        }
        return sb.toString();
    }


    @Override
    public int evaluate(final int x) {
        return operation(left.evaluate(x), right.evaluate(x));
    }

    @Override
    public int evaluate(final int x, int y, int z) {
        return operation(left.evaluate(x, y, z), right.evaluate(x, y, z));
    }

    @Override
    public double evaluateD(final Map<String, Double> variables) {
        return operation(left.evaluateD(variables), right.evaluateD(variables));
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        AbstractBinaryOperation that = (AbstractBinaryOperation) object;
        return Objects.equals(left, that.left) && Objects.equals(right, that.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(left, right, getClass());
    }

    @Override
    public int getPriority() {
        return priority;
    }

    protected abstract String operator();

    protected abstract int operation(final int num1, final int num2);

    protected abstract double operation(final double num1, final double num2);
}
