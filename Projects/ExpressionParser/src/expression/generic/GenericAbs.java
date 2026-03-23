package expression.generic;

public class GenericAbs extends AbstractUnaryOperation {
    public GenericAbs(MyExpression expression) {
        super(expression);
    }

    @Override
    protected <E> E operation(E num, Generic<E> generic) {
        return generic.abs(num);
    }
}
