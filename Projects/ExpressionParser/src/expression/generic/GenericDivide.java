package expression.generic;

public class GenericDivide extends AbstractBinaryOperation {
    public GenericDivide(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    protected <E> E operation(E num1, E num2, Generic<E> generic) {
        return generic.divide(num1, num2);
    }
}
