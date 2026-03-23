package expression.generic;

import expression.MyMath;
import expression.exceptions.CheckedMyMath;
import expression.exceptions.DivisionByZeroException;
import expression.exceptions.ParsingException;

public class IntegerWithoutOverflowGeneric implements Generic<Integer> {
    private int x, y, z;

    public IntegerWithoutOverflowGeneric() {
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
        return num1 * num2;
    }

    @Override
    public Integer divide(Integer num1, Integer num2) {
        if (num2 == 0) {
            throw new DivisionByZeroException();
        }
        return num1 / num2;
    }

    @Override
    public Integer add(Integer num1, Integer num2) {
        return num1 + num2;
    }

    @Override
    public Integer subtract(Integer num1, Integer num2) {
        return num1 - num2;
    }

    @Override
    public Integer mod(Integer num1, Integer num2) {
        return CheckedMyMath.mod(num1, num2);
    }

    @Override
    public Integer negate(Integer num) {
        return -num;
    }

    @Override
    public Integer abs(Integer num) {
        return MyMath.abs(num);
    }

    @Override
    public Integer square(Integer num) {
        return num * num;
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
