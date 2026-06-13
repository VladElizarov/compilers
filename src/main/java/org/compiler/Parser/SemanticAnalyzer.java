package org.compiler.Parser;

import org.compiler.Parser.Expressions.*;
import java.util.ArrayList;
import java.util.List;

public class SemanticAnalyzer {
    private SemanticEnvironment environment = new SemanticEnvironment();
    private final List<String> errors = new ArrayList<>();
    private boolean inAssignment = false;

    public void analyze(Iterable<Statement> statements) {
        for (Statement statement : statements) {
            visitStatement(statement);
        }

        checkUnusedVariables();
        checkUninitializedVariables();
    }

    private void checkUnusedVariables() {
        List<String> unusedVariables = environment.getUnusedVariables();
        for (String varName : unusedVariables) {
            errors.add("Warning: Variable '" + varName + "' is defined but never used.");
        }
    }

    private void checkUninitializedVariables() {
        List<String> uninitializedVariables = environment.getUninitializedVariables();
        for (String varName : uninitializedVariables) {
            errors.add("Warning: Variable '" + varName + "' is defined but never initialized.");
        }
    }

    public void visitStatement(Statement statement) {
        if (statement instanceof VarStatement varStatement) {
            boolean hasInitializer = varStatement.getInitializer() != null;

            if (hasInitializer) {
                visitExpression(varStatement.getInitializer());
            }

            if (!environment.defineVariable(varStatement.getName(), hasInitializer)) {
                errors.add("Variable '" + varStatement.getName() + "' is already defined.");
            }
        } else if (statement instanceof PrintStatement printStatement) {
            visitExpression(printStatement.getExpression());
        } else if (statement instanceof ExpressionStatement expressionStatement) {
            visitExpression(expressionStatement.getExpression());
        } else if (statement instanceof BlockStatement blockStatement) {

            SemanticEnvironment previousEnvironment = environment;
            environment = new SemanticEnvironment(previousEnvironment);

            for (Statement innerStatement : blockStatement.getStatements()) {
                visitStatement(innerStatement);
            }

            List<String> unusedInBlock = environment.getUnusedVariables();
            for (String varName : unusedInBlock) {
                errors.add("Warning: Variable '" + varName + "' is defined in block but never used.");
            }

            List<String> uninitializedInBlock = environment.getUninitializedVariables();
            for (String varName : uninitializedInBlock) {
                errors.add("Warning: Variable '" + varName + "' is defined in block but never initialized.");
            }

            environment = previousEnvironment;
        } else if (statement instanceof IfStatement ifStatement) {

            visitExpression(ifStatement.getCondition());
            visitStatement(ifStatement.getThenBranch());

            if (ifStatement.getElseBranch() != null) {
                visitStatement(ifStatement.getElseBranch());
            }
        } else if (statement instanceof WhileStatement whileStatement) {

            visitExpression(whileStatement.getCondition());
            visitStatement(whileStatement.getBody());
        } else {
            errors.add("Unsupported statement type: " + statement.getClass().getSimpleName());
        }
    }

    public void visitExpression(Expression expression) {
        if (expression instanceof VariableExpression v) {
            if (!environment.isVariableDefined(v.getName())) {
                errors.add("Variable '" + v.getName() + "' is not defined.");
            } else {
                if (!environment.isVariableInitialized(v.getName())) {
                    errors.add("Variable '" + v.getName() + "' may be used before initialization.");
                }
                environment.markVariableAsUsed(v.getName());
            }
        } else if (expression instanceof AssignExpression a) {
            boolean previousInAssignment = inAssignment;
            inAssignment = true;

            visitExpression(a.getValue());

            inAssignment = previousInAssignment;

            if (!environment.isVariableDefined(a.getName())) {
                errors.add("Variable '" + a.getName() + "' is not defined.");
            } else {
                environment.markVariableAsInitialized(a.getName());
                environment.markVariableAsUsed(a.getName());
            }
        } else if (expression instanceof BinaryExpression b) {
            visitExpression(b.getLeft());
            visitExpression(b.getRight());

            checkBinaryExpressionForUninitialized(b);
        } else if (expression instanceof UnaryExpression u) {
            visitExpression(u.getRight());
        }
    }

    private void checkBinaryExpressionForUninitialized(BinaryExpression b) {
        if (b.getLeft() instanceof VariableExpression leftVar) {
            if (!environment.isVariableInitialized(leftVar.getName())) {
                errors.add("Variable '" + leftVar.getName() + "' may be used before initialization in binary operation.");
            }
        }
        if (b.getRight() instanceof VariableExpression rightVar) {
            if (!environment.isVariableInitialized(rightVar.getName())) {
                errors.add("Variable '" + rightVar.getName() + "' may be used before initialization in binary operation.");
            }
        }
    }

    public List<String> getErrors() {
        return errors;
    }
}