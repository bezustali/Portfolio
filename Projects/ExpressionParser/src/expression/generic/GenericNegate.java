package expression.generic;

public class GenericNegate implements MyExpression {
    MyExpression expression;

    public GenericNegate(MyExpression expression) {
        this.expression = expression;
    }

    @Override
    public <E> E evaluate(Generic<E> generic) {
        return generic.negate(expression.evaluate(generic));
    }
}
