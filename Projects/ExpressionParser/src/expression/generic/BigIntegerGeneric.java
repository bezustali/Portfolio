package expression.generic;

import expression.exceptions.DivisionByZeroException;

import java.math.BigInteger;

public class BigIntegerGeneric implements Generic<BigInteger> {
    private BigInteger x, y, z;

    public BigIntegerGeneric() {
    }

    @Override
    public BigInteger getX() {
        return x;
    }

    @Override
    public BigInteger getY() {
        return y;
    }

    @Override
    public BigInteger getZ() {
        return z;
    }

    @Override
    public void setAll(int x, int y, int z) {
        this.x = new BigInteger(String.valueOf(x));
        this.y = new BigInteger(String.valueOf(y));
        this.z = new BigInteger(String.valueOf(z));
    }

    @Override
    public BigInteger multiply(BigInteger num1, BigInteger num2) {
        return num1.multiply(num2);
    }

    @Override
    public BigInteger divide(BigInteger num1, BigInteger num2) {
        if (num2.equals(BigInteger.ZERO)) {
            throw new DivisionByZeroException();
        }
        return num1.divide(num2);
    }

    @Override
    public BigInteger add(BigInteger num1, BigInteger num2) {
        return num1.add(num2);
    }

    @Override
    public BigInteger subtract(BigInteger num1, BigInteger num2) {
        return num1.subtract(num2);
    }

    @Override
    public BigInteger negate(BigInteger num) {
        return num.negate();
    }

    @Override
    public BigInteger abs(BigInteger num) {
        return num.abs();
    }

    @Override
    public BigInteger square(BigInteger num) {
        return num.multiply(num);
    }

    @Override
    public BigInteger mod(BigInteger num1, BigInteger num2) {
        if (num2.compareTo(BigInteger.ZERO) <= 0) {
            throw new DivisionByZeroException();
        }
        return num1.mod(num2);
    }

    @Override
    public BigInteger parse(BaseParser parser, boolean isNegative) {
        return new BigInteger(ParsingUtils.parseInt(parser, isNegative));
    }

    @Override
    public <T> BigInteger parse(T value) {
        return new BigInteger(value.toString());
    }
}
