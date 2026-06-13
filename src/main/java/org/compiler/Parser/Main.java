package org.compiler.Parser;

public class Main {
    public static void main(String[] args) {
        // Program generator
        var generator = new RandomProgramGenerator();

        var randomCode = generator.generate(10);
        System.out.println(randomCode);

        // Lexer
        var lexer = new Lexer(randomCode);
        var tokens = lexer.tokenize();

        // Parser
        var parser = new Parser(tokens);
        var ast = parser.parse();

        System.out.println("Успешно распарсено: " + ast.size() + " инструкций на верхнем уровне.");

        // AST
        var printer = new AstPrinter();
        printer.print(ast);

        // Semantic analyzer
        var semanticAnalyzer = new SemanticAnalyzer();
        semanticAnalyzer.analyze(ast);

        var errors = semanticAnalyzer.getErrors();

        if (errors.isEmpty()) {
            System.out.println("Семантический анализ успешно завершен. Ошибок не найдено.");
        } else {
            System.out.println("Найдены ошибки семантического анализа:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
    }
}