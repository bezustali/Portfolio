package expression;

import java.util.Map;

public interface MyExpression extends Expression, TripleExpression, DoubleMapExpression {
    int evaluate(final int x);

    int evaluate(final int x, final int y, final int z);

    double evaluateD(final Map<String, Double> variables);

    String toString();

    String toMiniString();

    boolean equals(final Object object);

    int hashCode();

    int getPriority();
}
