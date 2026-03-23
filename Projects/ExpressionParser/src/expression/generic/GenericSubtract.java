package expression.generic;

public class GenericSubtract extends AbstractBinaryOperation {
    public GenericSubtract(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    protected <E> E operation(E num1, E num2, Generic<E> generic) {
        return generic.subtract(num1, num2);
    }
}

