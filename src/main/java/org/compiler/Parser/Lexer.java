package org.compiler.Parser;

import java.util.*;

public class Lexer {
    private final String input;
    private int position;
    private int line = 1;
    private int column = 1;

    private static final Map<String, TokenType> keywords = new HashMap<>();
    private static final Map<String, TokenType> operators = new HashMap<>();

    static {
        // Инициализация ключевых слов
        keywords.put("var", TokenType.VAR);
        keywords.put("print", TokenType.PRINT);
        keywords.put("if", TokenType.IF);
        keywords.put("else", TokenType.ELSE);
        keywords.put("while", TokenType.WHILE);

        // Инициализация операторов и пунктуации
        operators.put("==", TokenType.EQEQ);
        operators.put("!=", TokenType.NEQ);
        operators.put("<=", TokenType.LTEQ);
        operators.put(">=", TokenType.GTEQ);
        operators.put("&&", TokenType.AND);
        operators.put("||", TokenType.OR);
        operators.put("+", TokenType.PLUS);
        operators.put("-", TokenType.MINUS);
        operators.put("*", TokenType.STAR);
        operators.put("/", TokenType.SLASH);
        operators.put("=", TokenType.EQ);
        operators.put("<", TokenType.LT);
        operators.put(">", TokenType.GT);
        operators.put("!", TokenType.EXCL);
        operators.put("(", TokenType.LPAREN);
        operators.put(")", TokenType.RPAREN);
        operators.put("{", TokenType.LBRACE);
        operators.put("}", TokenType.RBRACE);
        operators.put(";", TokenType.SEMICOLON);
    }

    public Lexer(String input) {
        this.input = input != null ? input : "";
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (position < input.length()) {
            char current = peek();

            if (Character.isWhitespace(current)) {
                next();
                continue;
            }

            if (Character.isDigit(current)) {
                tokens.add(readNumber());
                continue;
            }

            if (Character.isLetter(current)) {
                tokens.add(readWord());
                continue;
            }

            tokens.add(readOperatorOrPunctuation());
        }

        tokens.add(new Token(TokenType.EOF, "\0", position, line, column));
        return tokens;
    }

    private Token readNumber() {
        int startPos = position;
        int startLine = line;
        int startCol = column;

        while (Character.isDigit(peek())) {
            next();
        }

        String text = input.substring(startPos, position);

        return new Token(TokenType.NUMBER, text, startPos, startLine, startCol);
    }

    private Token readWord() {
        int startPos = position;
        int startLine = line;
        int startCol = column;

        while (Character.isLetterOrDigit(peek())) {
            next();
        }

        String text = input.substring(startPos, position);
        TokenType type = keywords.getOrDefault(text, TokenType.ID);

        return new Token(type, text, startPos, startLine, startCol);
    }

    private Token readOperatorOrPunctuation() {
        int startPos = position;
        int startLine = line;
        int startCol = column;

        if (position + 1 < input.length()) {
            String twoChars = input.substring(position, position + 2);

            // пробуем считать операторы вида ==, !=
            if (operators.containsKey(twoChars)) {
                TokenType opType = operators.get(twoChars);
                next();
                next();

                return new Token(opType, twoChars, startPos, startLine, startCol);
            }
        }

        String oneChar = String.valueOf(input.charAt(position));
        if (operators.containsKey(oneChar)) {
            TokenType type = operators.get(oneChar);
            next();
            return new Token(type, oneChar, startPos, startLine, startCol);
        }

        char badChar = peek();
        throw new RuntimeException(String.format(
                "[Lexer Error] Unexpected character '%c' at Line %d, Column %d",
                badChar, startLine, startCol
        ));
    }

    private char peek() {
        return position >= input.length() ? '\0' : input.charAt(position);
    }

    private char next() {
        if (position >= input.length()) return '\0';

        char current = input.charAt(position++);

        if (current == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }

        return current;
    }
}