package org.compiler.Parser;

import org.compiler.Parser.Expressions.*;
import org.compiler.Parser.Expressions.Statement;

import java.util.List;


public class AstPrinter {

    // Главный метод для вывода всей программы
    public void print(List<Statement> statements) {
        System.out.println("Root (Program)");
        for (int i = 0; i < statements.size(); i++) {
            printNode(statements.get(i), "", i == statements.size() - 1);
        }
    }

    // Рекурсивный метод отрисовки
    private void printNode(Object node, String indent, boolean isLast) {
        if (node == null) return;

        // Рисуем веточку
        String marker = isLast ? "└── " : "├── ";
        System.out.print(indent + marker);

        // Подготавливаем отступ для дочерних элементов
        String childIndent = indent + (isLast ? "    " : "│   ");

        // Используем instanceof для определения типа узла
        if (node instanceof VarStatement) {
            VarStatement v = (VarStatement) node;
            System.out.println("VarStatement: " + v.getName());

            if (v.getInitializer() != null) {
                printNode(v.getInitializer(), childIndent, true);
            }
        }
        else if (node instanceof PrintStatement) {
            PrintStatement p = (PrintStatement) node;
            System.out.println("PrintStatement");
            printNode(p.getExpression(), childIndent, true);
        }
        else if (node instanceof IfStatement) {
            IfStatement i = (IfStatement) node;
            System.out.println("IfStatement");
            printNode(i.getCondition(), childIndent, false);
            printNode(i.getThenBranch(), childIndent, i.getElseBranch() == null);

            if (i.getElseBranch() != null) {
                printNode(i.getElseBranch(), childIndent, true);
            }
        }
        else if (node instanceof WhileStatement) {
            WhileStatement w = (WhileStatement) node;
            System.out.println("WhileStatement");
            printNode(w.getCondition(), childIndent, false);
            printNode(w.getBody(), childIndent, true);
        }
        else if (node instanceof BlockStatement) {
            BlockStatement b = (BlockStatement) node;
            System.out.println("BlockStatement");
            List<Statement> statements = b.getStatements();
            for (int j = 0; j < statements.size(); j++) {
                printNode(statements.get(j), childIndent, j == statements.size() - 1);
            }
        }
        else if (node instanceof ExpressionStatement) {
            ExpressionStatement e = (ExpressionStatement) node;
            System.out.println("ExpressionStatement");
            printNode(e.getExpression(), childIndent, true);
        }
        else if (node instanceof BinaryExpression) {
            BinaryExpression bin = (BinaryExpression) node;
            System.out.println("BinaryExpression: " + bin.getOperator());
            printNode(bin.getLeft(), childIndent, false);
            printNode(bin.getRight(), childIndent, true);
        }
        else if (node instanceof UnaryExpression) {
            UnaryExpression un = (UnaryExpression) node;
            System.out.println("UnaryExpression: " + un.getOperator());
            printNode(un.getRight(), childIndent, true);
        }
        else if (node instanceof AssignExpression) {
            AssignExpression assign = (AssignExpression) node;
            System.out.println("AssignExpression: " + assign.getName() + " =");
            printNode(assign.getValue(), childIndent, true);
        }
        else if (node instanceof NumberExpression) {
            NumberExpression num = (NumberExpression) node;
            System.out.println("Number: " + num.getValue());
        }
        else if (node instanceof StringExpression) {
            StringExpression str = (StringExpression) node;
            System.out.println("String: \"" + str.getValue() + "\"");
        }
        else if (node instanceof VariableExpression) {
            VariableExpression varExpr = (VariableExpression) node;
            System.out.println("Variable: " + varExpr.getName());
        }
        else {
            System.out.println("Unknown Node: " + node.getClass().getSimpleName());
        }
    }

    // Дополнительный метод для красивого вывода одного узла
    public void print(Statement statement) {
        printNode(statement, "", true);
    }

    // Дополнительный метод для красивого вывода выражения
    public void print(Expression expression) {
        printNode(expression, "", true);
    }
}
