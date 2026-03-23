package expression.generic;

import expression.exceptions.ParsingException;

public class Main {
    public static void main(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("Wrong number of arguments");
        }
        GenericTabulator tabulator = new GenericTabulator();
        try {
            Object[][][] result = tabulator.tabulate(args[0].substring(1), args[1], -2, 2, -2, 2, -2, 2);
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 5; j++) {
                    for (int k = 0; k < 5; k++) {
                        System.out.println("(x = " + (-2 + i) + ", y = " + (-2 + j) + ", z = " + (-2 + k) + ") = " + result[i][j][k]);
                    }
                }
            }
        } catch (ParsingException e) {
            System.err.println(args[1] + " is invalid expression");
        }
    }
}
