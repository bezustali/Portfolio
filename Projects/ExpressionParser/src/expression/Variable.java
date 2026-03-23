package expression;

import java.util.Map;
import java.util.Objects;

public class Variable implements MyExpression {
    private final String name;

    public Variable(final String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public String toMiniString() {
        return toString();
    }

    @Override
    public int evaluate(final int x) {
        return x;
    }

    @Override
    public int evaluate(final int x, final int y, final int z) {
        return switch (name.charAt(name.length() - 1)) {
            case 'x' -> x;
            case 'y' -> y;
            case 'z' -> z;
            default -> throw new IllegalArgumentException("Variable " + name + " not found");
        };
    }

    @Override
    public double evaluateD(final Map<String, Double> variables) {
        Double value = variables.get(name);
        if (value != null) {
            return variables.get(name);
        } else {
            throw new IllegalArgumentException("Variable " + name + " not found");
        }
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Variable variable = (Variable) object;
        return Objects.equals(name, variable.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }

    @Override
    public int getPriority() {
        return -1;
    }
}
