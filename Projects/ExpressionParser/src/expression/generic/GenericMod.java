package expression.generic;

public class GenericMod extends AbstractBinaryOperation{
    public GenericMod(MyExpression left, MyExpression right) {
        super(left, right);
    }

    @Override
    protected <E> E operation(E num1, E num2, Generic<E> generic) {
        return generic.mod(num1, num2);
    }
}
