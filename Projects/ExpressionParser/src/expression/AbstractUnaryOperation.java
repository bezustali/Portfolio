package expression;

import java.util.Map;
import java.util.Objects;

public abstract class AbstractUnaryOperation implements MyExpression {
    protected final MyExpression expression;
    private final int priority;

    public AbstractUnaryOperation(MyExpression expression, int priority) {
        this.expression = expression;
        this.priority = priority;
    }

    @Override
    public String toMiniString() {
        if (expression.getPriority() == -1) {
            return operator() + expression.toMiniString();
        } else {
            return operator() + "(" + expression.toMiniString() + ")";
        }
    }

    @Override
    public String toString() {
        return operator() + "(" + expression.toString() + ")";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        AbstractUnaryOperation that = (AbstractUnaryOperation) object;
        return Objects.equals(expression, that.expression);
    }

    @Override
    public int hashCode() {
        return Objects.hash(expression, getClass());
    }

    @Override
    public int evaluate(final int x) {
        return operation(expression.evaluate(x));
    }

    @Override
    public int evaluate(int x, int y, int z) {
        return operation(expression.evaluate(x, y, z));
    }

    @Override
    public double evaluateD(Map<String, Double> variables) {
        throw new UnsupportedOperationException("Method evaluateD is not supported for UnaryOperation.");
    }

    @Override
    public int getPriority() {
        return priority;
    }

    abstract protected String operator();

    abstract protected int operation(int num);
}
