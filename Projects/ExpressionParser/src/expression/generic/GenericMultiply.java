package expression.generic;

public class GenericMultiply extends AbstractBinaryOperation{
    public GenericMultiply(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    protected <E> E operation(E num1, E num2, Generic<E> generic) {
        return generic.multiply(num1, num2);
    }
}
