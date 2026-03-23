package expression.generic;

public class GenericSquare extends AbstractUnaryOperation{
    public GenericSquare(MyExpression expression) {
        super(expression);
    }

    @Override
    protected <E> E operation(E num, Generic<E> generic) {
        return generic.square(num);
    }
}
