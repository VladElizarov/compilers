package org.compiler.Parser.Expressions;

public class VarStatement extends Statement {
    private final String name;
    private final Expression initializer; // Может быть null, если разрешено писать просто "var x;"

    public VarStatement(String name, Expression initializer) {
        this.name = name;
        this.initializer = initializer;
    }

    public String getName() {
        return name;
    }

    public Expression getInitializer() {
        return initializer;
    }

    public boolean hasInitializer() {
        return initializer != null;
    }
}
