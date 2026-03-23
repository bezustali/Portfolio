package expression.generic;

public interface MyExpression {
    <E> E evaluate(Generic<E> generic);
}
