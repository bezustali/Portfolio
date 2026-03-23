package expression.generic;

import expression.exceptions.ParsingException;

public class DoubleGeneric implements Generic<Double> {
    private double x, y, z;

    public DoubleGeneric() {
    }

    @Override
    public Double getX() {
        return x;
    }

    @Override
    public Double getY() {
        return y;
    }

    @Override
    public Double getZ() {
        return z;
    }

    @Override
    public void setAll(int x, int y, int z) {
        this.x = Double.parseDouble(String.valueOf(x));
        this.y = Double.parseDouble(String.valueOf(y));
        this.z = Double.parseDouble(String.valueOf(z));
    }

    @Override
    public Double multiply(Double num1, Double num2) {
        return num1 * num2;
    }

    @Override
    public Double divide(Double num1, Double num2) {
        return num1 / num2;
    }

    @Override
    public Double add(Double num1, Double num2) {
        return num1 + num2;
    }

    @Override
    public Double subtract(Double num1, Double num2) {
        return num1 - num2;
    }

    @Override
    public Double negate(Double num) {
        return -num;
    }

    @Override
    public Double abs(Double num) {
        return Math.abs(num);
    }

    @Override
    public Double square(Double num) {
        return num * num;
    }

    @Override
    public Double mod(Double num1, Double num2) {
        return num1 % num2;
    }

    @Override
    public Double parse(BaseParser parser, boolean isNegative) throws ParsingException {
        StringBuilder sb = new StringBuilder();
        if (isNegative) {
            sb.append('-');
        }
        ParsingUtils.parseDigits(parser, sb);
        parser.take('.');
        ParsingUtils.parseDigits(parser, sb);
        try {
            return Double.parseDouble(sb.toString());
        } catch (final NumberFormatException e) {
            throw parser.unexpectedParsingResultError("Invalid double: " + sb);
        }
    }

    @Override
    public <T> Double parse(T value) {
        return Double.parseDouble(value.toString());
    }
}
