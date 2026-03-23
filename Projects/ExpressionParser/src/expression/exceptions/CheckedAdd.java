package expression.exceptions;

import expression.Add;
import expression.MyExpression;

public class CheckedAdd extends Add {
    public CheckedAdd(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    public int operation(int num1, int num2) {
        return CheckedMyMath.add(num1, num2);
    }
}
