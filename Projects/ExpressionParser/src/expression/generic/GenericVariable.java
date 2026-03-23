package expression.generic;

public class GenericVariable implements MyExpression {
    String name;

    public GenericVariable(String name) {
        this.name = name;
    }

    @Override
    public <E> E evaluate(Generic<E> generic) {
        return switch (name) {
            case "x" -> generic.getX();
            case "y" -> generic.getY();
            case "z" -> generic.getZ();
            default -> null;
        };
    }
}
