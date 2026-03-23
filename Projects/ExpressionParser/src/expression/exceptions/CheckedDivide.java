package expression.exceptions;

import expression.Divide;
import expression.MyExpression;

public class CheckedDivide extends Divide {
    public CheckedDivide(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    public int operation(int num1, int num2) {
        return CheckedMyMath.divide(num1, num2);
    }
}
