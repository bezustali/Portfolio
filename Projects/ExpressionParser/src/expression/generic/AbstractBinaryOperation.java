package expression.generic;

public abstract class AbstractBinaryOperation implements MyExpression {
    MyExpression left;
    MyExpression right;

    public AbstractBinaryOperation(MyExpression left, MyExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public <E> E evaluate(Generic<E> generic) {
        return operation(left.evaluate(generic), right.evaluate(generic), generic);
    }

    protected abstract <E> E operation(E num1, E num2, Generic<E> generic);
}
