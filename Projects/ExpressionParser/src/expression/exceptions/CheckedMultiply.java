package expression.exceptions;

import expression.Multiply;
import expression.MyExpression;

public class CheckedMultiply extends Multiply {
    public CheckedMultiply(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    public int operation(int num1, int num2) {
        return CheckedMyMath.multiply(num1, num2);
    }
}
