package expression.generic;

public class GenericAdd extends AbstractBinaryOperation {
    public GenericAdd(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    protected <E> E operation(E num1, E num2, Generic<E> generic) {
        return generic.add(num1, num2);
    }
}
