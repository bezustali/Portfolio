package expression.generic;

import expression.exceptions.CheckedMyMath;
import expression.exceptions.ParsingException;

public class IntegerGeneric implements Generic<Integer> {
    private int x, y, z;

    public IntegerGeneric() {
    }

    @Override
    public Integer getX() {
        return x;
    }

    @Override
    public Integer getY() {
        return y;
    }

    @Override
    public Integer getZ() {
        return z;
    }

    @Override
    public void setAll(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public Integer multiply(Integer num1, Integer num2) {
        return CheckedMyMath.multiply(num1, num2);
    }

    @Override
    public Integer divide(Integer num1, Integer num2) {
        return CheckedMyMath.divide(num1, num2);
    }

    @Override
    public Integer add(Integer num1, Integer num2) {
        return CheckedMyMath.add(num1, num2);
    }

    @Override
    public Integer subtract(Integer num1, Integer num2) {
        return CheckedMyMath.subtract(num1, num2);
    }

    @Override
    public Integer mod(Integer num1, Integer num2) {
        return CheckedMyMath.mod(num1, num2);
    }

    @Override
    public Integer negate(Integer num) {
        return CheckedMyMath.negate(num);
    }

    @Override
    public Integer abs(Integer num) {
        return CheckedMyMath.abs(num);
    }

    @Override
    public Integer square(Integer num) {
        return CheckedMyMath.pow(num, 2);
    }

    @Override
    public Integer parse(BaseParser parser, boolean isNegative) throws ParsingException {
        return ParsingUtils.takeInteger(parser, isNegative);
    }

    @Override
    public <T> Integer parse(T value) {
        return Integer.parseInt(value.toString());
    }
}
