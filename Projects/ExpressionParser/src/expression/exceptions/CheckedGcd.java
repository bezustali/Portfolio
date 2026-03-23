package expression.exceptions;

import expression.Gcd;
import expression.MyExpression;

public class CheckedGcd extends Gcd {
    public CheckedGcd(MyExpression left, MyExpression right) {
        super(left, right);
    }
}
