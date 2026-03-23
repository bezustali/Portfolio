package expression.exceptions;

import expression.MyExpression;
import expression.Square;

public class CheckedSquare extends Square {
    public CheckedSquare(MyExpression expression) {
        super(expression);
    }

    @Override
    public int operation(int num) {
        return CheckedMyMath.multiply(num, num);
    }
}
