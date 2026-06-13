package org.compiler.Parser.Expressions;

import org.compiler.Parser.TokenType;

public class BinaryExpression extends Expression {
    private final Expression left;
    private final TokenType operator; // Храним тип оператора (PLUS, MINUS, EQEQ, AND и т.д.)
    private final Expression right;

    public BinaryExpression(Expression left, TokenType operator, Expression right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    public Expression getLeft() {
        return left;
    }

    public TokenType getOperator() {
        return operator;
    }

    public Expression getRight() {
        return right;
    }
}
