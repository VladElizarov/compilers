package org.compiler.Parser.Expressions;

import org.compiler.Parser.TokenType;

public class UnaryExpression extends Expression {
    private final TokenType operator; // MINUS или EXCL (!)
    private final Expression right;

    public UnaryExpression(TokenType operator, Expression right) {
        this.operator = operator;
        this.right = right;
    }

    public TokenType getOperator() {
        return operator;
    }

    public Expression getRight() {
        return right;
    }
}
