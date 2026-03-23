package expression.exceptions;

import expression.Lcm;
import expression.MyMath;
import expression.MyExpression;

public class CheckedLcm extends Lcm {
    public CheckedLcm(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    public int operation(int num1, int num2) {
        return CheckedMyMath.lcm(num1, num2);
    }
}
