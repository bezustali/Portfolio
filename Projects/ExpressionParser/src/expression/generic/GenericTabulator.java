package expression.generic;

import expression.exceptions.CalculatingException;
import expression.exceptions.ParsingException;

public class GenericTabulator implements Tabulator {
    public GenericTabulator() {
    }

    @Override
    public Object[][][] tabulate(String mode, String expression, int x1, int x2, int y1, int y2, int z1, int z2) throws ParsingException {
        MyExpression expr;
        ExpressionParser parser = new ExpressionParser();
        Generic<?> generic;
        Object[][][] result = new Object[x2 - x1 + 1][y2 - y1 + 1][z2 - z1 + 1];
        switch (mode) {
            case "i" -> generic = new IntegerGeneric();

            case "d" -> generic = new DoubleGeneric();

            case "bi" -> generic = new BigIntegerGeneric();

            case "u" -> generic = new IntegerWithoutOverflowGeneric();

            case "if" -> generic = new FixedPointGeneric();

            default -> throw new IllegalArgumentException("Unknown mode: " + mode);
        }
        expr = parser.parse(expression, generic);
        for (int i = 0; i <= x2 - x1; i++) {
            for (int j = 0; j <= y2 - y1; j++) {
                for (int k = 0; k <= z2 - z1; k++) {
                    generic.setAll(x1 + i, y1 + j, z1 + k);
                    try {
                        result[i][j][k] = expr.evaluate(generic);
                    } catch (CalculatingException e) {
                        result[i][j][k] = null;
                    }
                }
            }
        }

        return result;
    }
}
