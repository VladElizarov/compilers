package org.compiler.Parser.Expressions;

public class IfStatement extends Statement {
    private final Expression condition;
    private final Statement thenBranch; // То, что выполняется, если true
    private final Statement elseBranch; // Может быть null, если блока else нет

    public IfStatement(Expression condition, Statement thenBranch) {
        this(condition, thenBranch, null);
    }

    public IfStatement(Expression condition, Statement thenBranch, Statement elseBranch) {
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }

    public Expression getCondition() {
        return condition;
    }

    public Statement getThenBranch() {
        return thenBranch;
    }

    public Statement getElseBranch() {
        return elseBranch;
    }

    public boolean hasElseBranch() {
        return elseBranch != null;
    }
}
