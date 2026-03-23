package expression.exceptions;

import expression.MyExpression;
import expression.TetrationSquare;

public class CheckedTetrationSquare extends TetrationSquare {
    public CheckedTetrationSquare(MyExpression expression) {
        super(expression);
    }

    @Override
    public int operation(int num) {
        if (num <= 0) {
            throw new IllegalArgumentException("Tetration functions cannot accept " + num + " as an argument");
        }
        return CheckedMyMath.pow(num, num);
    }
}
