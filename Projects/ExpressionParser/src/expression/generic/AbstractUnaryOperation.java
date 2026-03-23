package expression.generic;

public abstract class AbstractUnaryOperation implements MyExpression {
    private final MyExpression expression;

    public AbstractUnaryOperation(MyExpression expression) {
        this.expression = expression;
    }

    @Override
    public <E> E evaluate(Generic<E> generic) {
        return operation(expression.evaluate(generic), generic);
    }

    protected abstract <E> E operation(E num, Generic<E> generic);
}
