package expression.generic;

import expression.exceptions.ParsingException;

public class ParsingUtils {
    public static int takeInteger(BaseParser parser, boolean isNegative) throws ParsingException {
        String value = parseInt(parser, isNegative);
        try {
            return Integer.parseInt(value);
        } catch (final NumberFormatException e) {
            throw parser.unexpectedParsingResultError("Invalid integer: " + value);
        }
    }

    public static String parseInt(BaseParser parser, boolean isNegative) {
        StringBuilder value = new StringBuilder();
        if (isNegative) {
            value.append('-');
        }
        parseDigits(parser, value);
        return value.toString();
    }

    public static void parseDigits(BaseParser parser, StringBuilder sb) {
        while (parser.between('0', '9')) {
            sb.append(parser.take());
        }
    }
}
