package expression.exceptions;

import expression.MyExpression;
import expression.Negate;

public class CheckedNegate extends Negate {
    public CheckedNegate(MyExpression expression) {
        super(expression);
    }

    @Override
    public int operation(int num) {
        return CheckedMyMath.negate(num);
    }
}
