package expression.parser;

public interface CharSource {
    boolean hasNext();
    char next();
    void undo(int count);
    IllegalArgumentException error(String message);
}
