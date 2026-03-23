package expression.exceptions;

import expression.Cube;
import expression.MyExpression;

public class CheckedCube extends Cube {
    public CheckedCube(MyExpression expression) {
        super(expression);
    }

    @Override
    public int operation(int num) {
        return CheckedMyMath.multiply(CheckedMyMath.multiply(num, num), num);
    }
}
