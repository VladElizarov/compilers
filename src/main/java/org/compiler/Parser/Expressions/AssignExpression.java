package org.compiler.Parser.Expressions;

public class AssignExpression extends Expression {
    private final String name; // Имя переменной, в которую записываем
    private final Expression value; // То, что записываем

    public AssignExpression(String name, Expression value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public Expression getValue() {
        return value;
    }
}
