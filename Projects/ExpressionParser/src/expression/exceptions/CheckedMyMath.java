package expression.exceptions;

import expression.MyMath;

public class CheckedMyMath {
    public static int multiply(int a, int b) {
        int intermediateResult = a * b;
        if ((a != 0 && intermediateResult / a != b)
                || (a == -1 && b == Integer.MIN_VALUE)
                || (b == -1 && a == Integer.MIN_VALUE)) {
            throw new ValueOutOfRangeException(a + " * " + b);
        }
        return intermediateResult;
    }

    public static int divide(int a, int b) {
        if (b == 0) {
            throw new DivisionByZeroException();
        }
        if (a == Integer.MIN_VALUE && b == -1) {
            throw new ValueOutOfRangeException(a + " / " + b);
        }
        return a / b;
    }

    public static int add(int a, int b) {
        int intermediateResult = a + b;
        if ((a > 0 && b > 0 && intermediateResult <= 0)
                || (a < 0 && b < 0 && intermediateResult >= 0)) {
            throw new ValueOutOfRangeException(a + " + " + b);
        }
        return intermediateResult;
    }

    public static int subtract(int a, int b) {
        int intermediateResult = a - b;
        if ((a >= 0 && b <= 0 && intermediateResult < 0)
                || (a <= 0 && b >= 0 && intermediateResult > 0)) {
            throw new ValueOutOfRangeException(a + " - " + b);
        }
        return intermediateResult;
    }

    public static int mod(int a, int b) {
        if (b == 0) {
            throw new DivisionByZeroException();
        }
        return a % b;
    }

    public static int negate(int a) {
        if (a == Integer.MIN_VALUE) {
            throw new ValueOutOfRangeException("-" + a);
        }
        return -a;
    }

    public static int abs(int a) {
        if (a == Integer.MIN_VALUE) {
            throw new ValueOutOfRangeException("abs(" + a + ")");
        }
        if (a < 0) {
            return -a;
        } else {
            return a;
        }
    }

    public static int lcm(int a, int b) {
        int gcd = MyMath.gcd(a, b);
        if (gcd == 0) {
            return 0;
        } else {
            return CheckedMyMath.multiply(a / gcd, b);
        }
    }

    public static int pow(int a, int b) {
        if (b <= 0) {
            return 1;
        }
        int intermediateResult = pow(a, b / 2);
        int square = multiply(intermediateResult, intermediateResult);
        if (b % 2 == 0) {
            return square;
        } else {
            return multiply(square, a);
        }
    }
}
