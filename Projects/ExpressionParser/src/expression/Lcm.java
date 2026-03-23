package expression;

public class Lcm extends AbstractBinaryOperation {
    public Lcm(MyExpression left, MyExpression right) {
        super(left, right, 3, false);
    }

    @Override
    protected String operator() {
        return "lcm";
    }

    @Override
    public String toMiniString(){
        StringBuilder sb = new StringBuilder();
        sb.append(left.toMiniString());
        sb.append(" ").append(operator()).append(" ");
        if (right instanceof Gcd) {
            sb.append("(").append(right.toMiniString()).append(")");
        } else {
            sb.append(right.toMiniString());
        }
        return sb.toString();
    }

    @Override
    protected int operation(int num1, int num2) {
        return MyMath.lcm(num1, num2);
    }

    @Override
    protected double operation(double num1, double num2) {
        throw new UnsupportedOperationException("Lcm does not support computations in double.");
    }
}
