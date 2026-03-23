package expression.generic;

import expression.exceptions.ParsingException;
import expression.exceptions.UnexpectedParsingResultException;

public interface Generic<E> {
    E getX();

    E getY();

    E getZ();

    void setAll(int x, int y, int z);

    E multiply(E num1, E num2);

    E divide(E num1, E num2);

    E add(E num1, E num2);

    E subtract(E num1, E num2);

    E mod(E num1, E num2);

    E negate(E num);

    E abs(E num);

    E square(E num);

    E parse(BaseParser parser, boolean isNegative) throws ParsingException;

    <T> E parse(T value);

}
