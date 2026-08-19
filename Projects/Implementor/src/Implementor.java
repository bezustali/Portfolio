import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.*;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Collectors;

/**
 * Implementation of the {@link JarImpler} interface.
 * <p>
 * This class provides functionality to generate Java source code that implements
 * a given interface or extends a given class. It also supports compiling the generated
 * code and packaging it into a {@code .jar} file.
 *
 * @author Ivan Pakhovskiy
 */
public class Implementor implements JarImpler {

    /**
     * Default constructor for {@link Implementor}
     */
    public Implementor() {
    }

    /**
     * The main point of the application.
     * <p>
     * Usage:
     * <ul>
     *     <li>{@code java Implementor <class-name>}
     *     - generates the source code for the specified class.</li>
     *     <li>{@code java Implementor -jar <class-name> <jar-file>}
     *     - generates, compiles and packages the implementation into a {@code .jar} file.</li>
     * </ul>
     *
     * @param args command-line arguments.
     */
    public static void main(final String[] args) {
        if (args == null || (args.length != 1 && args.length != 3) || Arrays.stream(args).anyMatch(Objects::isNull)) {
            System.err.println("Usage:");
            System.err.println("java Implementor <class-name>");
            System.err.println("java Implementor -jar <class-name> <jar-file>");
            return;
        }

        if (args.length == 3 && !"-jar".equals(args[0])) {
            System.err.println("Unknown key: " + args[0] + ". Expected '-jar'.");
            return;
        }

        try {
            final int classNameIndex = args.length == 1 ? 0 : 1;
            final Class<?> token = Class.forName(args[classNameIndex]);
            final Implementor implementor = new Implementor();
            if (args.length == 1) {
                final Path root = Path.of(".");
                implementor.implement(token, root);
            } else {
                final Path jarFile = Path.of(args[2]);
                implementor.implementJar(token, jarFile);
            }

        } catch (final InvalidPathException e) {
            System.err.println("Invalid path: " + e.getInput());
        } catch (final ClassNotFoundException e) {
            System.err.println("Unknown class name: " + e.getMessage());
        } catch (final ImplerException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void implementJar(final Class<?> token, final Path jarFile) throws ImplerException {
        final Path root = Path.of(".");
        implement(token, root);

        final Path resultPath = getFilePath(token, root, Extension.JAVA);
        final Path classPath = getFilePath(token, root, Extension.CLASS);

        compileFile(resultPath, token);

        final Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        try (final JarOutputStream jarOutputStream = new JarOutputStream(Files.newOutputStream(jarFile), manifest)) {
            final String entryName = token.getPackageName().replace('.', '/') + "/" + token.getSimpleName() + "Impl.class";
            jarOutputStream.putNextEntry(new JarEntry(entryName));
            Files.copy(classPath, jarOutputStream);
            jarOutputStream.closeEntry();
        } catch (final IOException e) {
            throw new ImplerException("Failed to generate jar file.");
        }

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void implement(final Class<?> token, final Path root) throws ImplerException {
        validate(token);

        final List<Constructor<?>> constructors = getConstructors(token);
        final Set<MethodWrapper> methods = getMethods(token);

        final String className = getImplName(token);
        final String packageName = token.getPackageName();
        final Path resultPath = getFilePath(token, root, Extension.JAVA);
        final Path pathParent = resultPath.getParent();
        if (pathParent != null) {
            try {
                Files.createDirectories(pathParent);
            } catch (final IOException ignored) {
            }
        }

        try (final BufferedWriter writer = Files.newBufferedWriter(resultPath)) {
            generatePackageDefinition(packageName, writer);
            generateClassDefinition(token, className, writer);
            generateConstructors(constructors, className, writer);
            generateMethods(methods, writer);
            writer.write("}");
            writer.newLine();
        } catch (final IOException e) {
            throw new ImplerException("Failed to write generated code to output file: " + resultPath.toAbsolutePath());
        }
    }

    /**
     * Generates the name of the implementation class.
     * <p>
     * The generated name is the origin class name append with the {@code Impl} suffix.
     *
     * @param token the type token of base class of interface.
     * @return the name of implementation class or interface as a {@link String}.
     */
    private static String getImplName(final Class<?> token) {
        return token.getSimpleName() + "Impl";
    }

    /**
     * Resolves the full file path for generated file based on the package name.
     *
     * @param token     the type token of the base class or interface.
     * @param root      the root directory path.
     * @param extension the file extension (e.g. {@code .java} or {@code .class}).
     * @return the resolved file path as a {@link String}.
     */
    private static Path getFilePath(final Class<?> token, final Path root, final Extension extension) {
        final String packagePath = token.getPackageName().replace('.', File.separatorChar);
        return root.resolve(packagePath).resolve(getImplName(token) + extension.getValue());
    }

    /**
     * Compiles the generated {@code .java} file.
     *
     * @param file  file the path to the {@code .java} file to be compiled.
     * @param token the type token used to resolve the classpath required for compilation.
     * @throws ImplerException if the compiler cannot be found or compilation fails.
     */
    private static void compileFile(final Path file, final Class<?> token) throws ImplerException {
        final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new ImplerException("Could not find java compiler, include tools.jar to classpath");
        }

        final String classpath;
        try {
            classpath = Path.of(token.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        } catch (final URISyntaxException e) {
            throw new ImplerException("Failed to get URI for token.", e);
        }

        final String[] args = {
                "-cp", classpath,
                "-encoding", StandardCharsets.UTF_8.name(),
                file.toString()
        };

        final int exitCode = compiler.run(null, null, null, args);
        if (exitCode != 0) {
            throw new ImplerException("Compiler exit code " + exitCode);
        }
    }

    /**
     * Writes the package definition to the output writer.
     *
     * @param packageName the name of the package.
     * @param writer      the {@link BufferedWriter} to write to.
     * @throws IOException if an error occurs during wiring into output.
     */
    private static void generatePackageDefinition(final String packageName, final BufferedWriter writer) throws IOException {
        if (!packageName.isEmpty()) {
            writer.write(escapeUnicode("package %s;%n%n".formatted(packageName)));
        }
    }

    /**
     * Writes the class definition header to the output writer.
     *
     * @param token     the type token of the base class or the interface.
     * @param className the name of the generated implementation class.
     * @param writer    the {@link BufferedWriter} to write to.
     * @throws IOException if an error occurs during wiring into output.
     */
    private static void generateClassDefinition(final Class<?> token, final String className, final BufferedWriter writer) throws IOException {
        final String keyword = token.isInterface() ? "implements" : "extends";
        writer.write(escapeUnicode("public class %s %s %s {%n".formatted(className, keyword, token.getCanonicalName())));
    }

    /**
     * Generates and writes the required constructors for the implementation class.
     *
     * @param constructors the list of parent constructors to delegate to.
     * @param className    the name of the generated implementation class.
     * @param writer       the {@link BufferedWriter} to write to.
     * @throws IOException if an error occurs during wiring into output.
     */
    private static void generateConstructors(final List<Constructor<?>> constructors, final String className, final BufferedWriter writer) throws IOException {
        for (final Constructor<?> constructor : constructors) {
            final String body = "super(" + getArgumentNames(constructor) + ");";
            generateExecutable(constructor, Modifier.constructorModifiers(), "", className, body, writer);
        }
    }

    /**
     * Generates and writers implementations for all abstract methods in the class or interface.
     *
     * @param methodWrappers a set of method wrappers containing the methods to be implemented
     * @param writer         the {@link BufferedWriter} to write to.
     * @throws IOException if an error occurs during wiring into output.
     */
    private static void generateMethods(final Set<MethodWrapper> methodWrappers, final BufferedWriter writer) throws IOException {
        for (final MethodWrapper methodWrapper : methodWrappers) {
            final Method method = methodWrapper.method();
            if (Modifier.isAbstract(method.getModifiers())) {
                final Class<?> returnType = method.getReturnType();
                generateExecutable(method, Modifier.methodModifiers(), returnType.getCanonicalName(), method.getName(), getReturnStatement(returnType), writer);
            }
        }
    }

    /**
     * Writes a single executable block (constructor or method) to the generated code.
     *
     * @param executable    the {@link Executable} (method or constructor).
     * @param modifiersMask a mask to filter the correct modifiers for the executable.
     * @param returnType    the string representation of the return type.
     * @param name          the name of the method or constructor.
     * @param body          the body content of executable.
     * @param writer        the {@link BufferedWriter} to write to.
     * @throws IOException if an error occurs during wiring into output.
     */
    private static void generateExecutable(final Executable executable, final int modifiersMask, final String returnType, final String name, final String body, final BufferedWriter writer) throws IOException {
        final String modifier = Modifier.toString(modifiersMask & executable.getModifiers() & ~Modifier.ABSTRACT);
        final String arguments = getParameters(executable);
        final String exceptions = getExceptions(executable);
        writer.write(escapeUnicode("%n\t%s %s %s(%s) %s {%n\t\t%s%n\t}%n".
                formatted(modifier, returnType, name, arguments, exceptions, body)));
    }

    /**
     * Extracts and formats the parameters of an executable.
     *
     * @param executable the {@link Executable} (method or constructor).
     * @return a formatted string representing the parameters.
     */
    private static String getParameters(final Executable executable) {
        return join(executable.getParameters(), "", p -> p.getType().getCanonicalName() + " " + p.getName());
    }

    /**
     * Extracts and formats the exceptions thrown by an executable.
     *
     * @param executable the {@link Executable} (method or constructor).
     * @return a formatted string representing the throws clause, or an empty string if none.
     */
    private static String getExceptions(final Executable executable) {
        return join(executable.getExceptionTypes(), "throws ", Class::getCanonicalName);
    }

    /**
     * Extracts and formats the argument names of an executable.
     *
     * @param executable the {@link Executable} (method or constructor).
     * @return a comma-separated string of argument names.
     */
    private static String getArgumentNames(final Executable executable) {
        return join(executable.getParameters(), "", Parameter::getName);
    }

    /**
     * A generic utility method to join elements of an array into a single string.
     *
     * @param array  the array to process.
     * @param prefix the prefix to prepend if the array is not empty.
     * @param mapper a function to map array elements to strings.
     * @param <T>    the type of elements in array.
     * @return a formatted joined string.
     */
    private static <T> String join(final T[] array, final String prefix, final Function<T, String> mapper) {
        if (array.length == 0) {
            return "";
        }
        return Arrays.stream(array)
                .map(mapper)
                .collect(Collectors.joining(", ", prefix, ""));
    }

    /**
     * Determines the default return statement string based on the return type.
     *
     * @param returnType the class type of the expected return value.
     * @return a string representing a default return statement (e.g., {@code "return false;"}).
     */
    private static String getReturnStatement(final Class<?> returnType) {
        final StringBuilder returnStatement = new StringBuilder("return ");
        if (returnType == boolean.class) {
            returnStatement.append("false");
        } else if (!returnType.isPrimitive()) {
            returnStatement.append("null");
        } else if (returnType != void.class) {
            returnStatement.append("0");
        }
        returnStatement.append(";");
        return returnStatement.toString();
    }

    /**
     * Validates whether a given class token is supported for implementation generation.
     *
     * @param token the type token to validate.
     * @throws ImplerException if the token represents an unsupported type (e.g., final, private, primitive).
     */
    private static void validate(final Class<?> token) throws ImplerException {
        final int modifiers = token.getModifiers();
        check(token, token.isSealed(), "sealed class");
        check(token, token.isPrimitive(), "primitive type");
        check(token, token.isArray(), "array type");
        check(token, token.isEnum() || token == Enum.class, "enum");
        check(token, token.isRecord() || token == Record.class, "record class");
        check(token, Modifier.isFinal(modifiers), "final class");
        check(token, Modifier.isPrivate(modifiers), "private class");
    }

    /**
     * Retrieves all accessible constructors for the specified class token.
     *
     * @param token the type token of the class to inspect.
     * @return a list of accessible constructors.
     * @throws ImplerException if no accessible constructors are found for a class.
     */
    private static List<Constructor<?>> getConstructors(final Class<?> token) throws ImplerException {
        if (token.isInterface()) {
            return Collections.emptyList();
        }
        final List<Constructor<?>> constructors = new ArrayList<>();
        for (final Constructor<?> constructor : token.getDeclaredConstructors()) {
            final int modifiers = constructor.getModifiers();
            if (!Modifier.isPrivate(modifiers)) {
                try {
                    validate(constructor);
                    constructors.add(constructor);
                } catch (final ImplerException ignored) {
                }
            }
        }
        if (constructors.isEmpty()) {
            throw new ImplerException("Cannot extend the %s because it has no accessible constructors."
                    .formatted(token.getCanonicalName()));
        }
        return constructors;
    }

    /**
     * Retrieves all non-private methods that must be implemented, including inherited ones.
     *
     * @param token the type token of the base class or interface.
     * @return a set of unique methods wrapped in {@link MethodWrapper} for correct hashing.
     * @throws ImplerException if an invalid method signature is encountered.
     */
    private static Set<MethodWrapper> getMethods(final Class<?> token) throws ImplerException {
        final Set<MethodWrapper> methods = new HashSet<>();
        addMethods(token.getMethods(), methods);
        Class<?> current = token;
        while (current != null) {
            addMethods(current.getDeclaredMethods(), methods);
            current = current.getSuperclass();
        }
        return methods;
    }

    /**
     * Validates and adds an array of methods to the given accumulator set.
     *
     * @param methods an array of methods to process.
     * @param acc     the accumulator set to add valid methods to.
     * @throws ImplerException if an invalid method is encountered.
     */
    private static void addMethods(final Method[] methods, final Set<MethodWrapper> acc) throws ImplerException {
        for (final Method method : methods) {
            if (!Modifier.isPrivate(method.getModifiers())) {
                validateMethod(method);
                acc.add(new MethodWrapper(method));
            }
        }
    }

    /**
     * Validates a method's return type and overall signature.
     *
     * @param method the method to validate.
     * @throws ImplerException if the method signature contains unsupported or private types.
     */
    private static void validateMethod(final Method method) throws ImplerException {
        checkType(method.getReturnType(), "Return Type");
        validate(method);
    }

    /**
     * Validates all parameter types and exception types of an executable.
     *
     * @param executable the method or constructor to validate.
     * @throws ImplerException if any type is private or inaccessible.
     */
    private static void validate(final Executable executable) throws ImplerException {
        checkTypes(executable.getParameterTypes(), "Parameter");
        checkTypes(executable.getExceptionTypes(), "Exception");
    }

    /**
     * Validates an array of classes to ensure none of them are private types.
     *
     * @param types an array of classes to validate.
     * @param label a string label used for error messaging.
     * @throws ImplerException if any class is private.
     */
    private static void checkTypes(final Class<?>[] types, final String label) throws ImplerException {
        for (final Class<?> type : types) {
            checkType(type, label);
        }
    }

    /**
     * Validates a single class to ensure it is not a private type.
     *
     * @param type  the class type to validate.
     * @param label a string label used for error messaging.
     * @throws ImplerException if the class is private.
     */
    private static void checkType(final Class<?> type, final String label) throws ImplerException {
        if (isPrivateType(type)) {
            throw new ImplerException("%s is private: %s".formatted(label, type.getCanonicalName()));
        }
    }

    /**
     * Checks whether a given class type, or any of its declaring (outer) classes, is private.
     *
     * @param type the class type to check.
     * @return {@code true} if the type or any enclosing type is private, {@code false} otherwise.
     */
    private static boolean isPrivateType(Class<?> type) {
        while (type.isArray()) {
            type = type.getComponentType();
        }
        if (type.isPrimitive()) {
            return false;
        }
        Class<?> current = type;
        while (current != null) {
            if (Modifier.isPrivate(current.getModifiers())) {
                return true;
            }
            current = current.getDeclaringClass();
        }
        return false;
    }


    /**
     * Helper method to throw an {@link ImplerException} if a given condition is met.
     *
     * @param token     the class token being validated.
     * @param condition the condition that, if {@code true}, triggers the exception.
     * @param message   the error message to include.
     * @throws ImplerException if the condition evaluates to {@code true}.
     */
    private static void check(
            final Class<?> token,
            final boolean condition,
            final String message
    ) throws ImplerException {
        if (condition) {
            cannotImplement(token, message);
        }
    }

    /**
     * Throws an {@link ImplerException} indicating that a class cannot be implemented.
     *
     * @param token   the class token that failed validation.
     * @param message the reason for the failure.
     * @throws ImplerException unconditionally.
     */
    private static void cannotImplement(final Class<?> token, final String message) throws ImplerException {
        throw new ImplerException("Cannot implement %s: ".formatted(message) + token.getName());
    }

    /**
     * Encodes non-ASCII characters in the given string into Unicode escape sequences.
     *
     * @param string the original {@link String} to be encoded.
     * @return a new {@link String} with all non-ASCII characters replaced by their corresponding
     * Unicode escape sequences.
     */
    private static String escapeUnicode(final String string) {
        final StringBuilder encoding = new StringBuilder();
        for (final char c : string.toCharArray()) {
            if (c < 128) {
                encoding.append(c);
            } else {
                encoding.append("\\u%04x".formatted((int) c));
            }
        }
        return encoding.toString();
    }

    /**
     * A record wrapper for {@link Method} instances.
     * Overrides {@code equals} and {@code hashCode} to provide correct comparison
     * of methods based on their name and parameter types, ignoring return types or declaring classes.
     *
     * @param method the underlying method being wrapped.
     */
    private record MethodWrapper(Method method) {

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean equals(final Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            final MethodWrapper that = (MethodWrapper) o;
            return Objects.equals(method.getName(), that.method.getName())
                    && Objects.deepEquals(method.getParameterTypes(), that.method.getParameterTypes());
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int hashCode() {
            return Objects.hash(method.getName(), Arrays.hashCode(method.getParameterTypes()));
        }
    }

    /**
     * File extensions used during the generation and compilation of the implementation.
     */
    private enum Extension {
        /**
         * Extension for generated Java source code files.
         */
        JAVA(".java"),

        /**
         * Extension for compiled Java class files.
         */
        CLASS(".class");

        /**
         * The string representation of the file extension.
         */
        private final String value;

        /**
         * Constructs a new {@link Extension} with the specified string value.
         *
         * @param value the string representation of the extension (e.g., {@code ".java"}).
         */
        Extension(final String value) {
            this.value = value;
        }

        /**
         * Retrieves the string representation of this file extension.
         *
         * @return the file extension as a {@link String}.
         */
        public String getValue() {
            return value;
        }
    }
}
