package expression.exceptions;

import expression.MyExpression;
import expression.Subtract;

public class CheckedSubtract extends Subtract {
    public CheckedSubtract(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    public int operation(int num1, int num2) {
        return CheckedMyMath.subtract(num1, num2);
    }
}
