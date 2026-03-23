package expression.generic;

public class GenericConst<E> implements MyExpression {
    E value;

    public GenericConst(E value) {
        this.value = value;
    }

    @Override
    public <T> T evaluate(Generic<T> generic) {
        return generic.parse(value);
    }
}
