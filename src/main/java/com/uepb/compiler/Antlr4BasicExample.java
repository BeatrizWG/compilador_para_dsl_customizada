
package com.uepb.compiler;

import com.uepb.ast.ProgramNode;
import com.uepb.exceptions.LexerException;
import com.uepb.exceptions.SyntaxException;
import com.uepb.gui.AstVisualizerFrame;
import com.uepb.gui.GuiVizualizerTask;
import com.uepb.interfaces.CompilerEngine;
import com.uepb.programaLexer;
import com.uepb.programaParser;
import com.uepb.symbols.VerificadorTipos;
import com.uepb.interpreter.Interpreter;

import java.io.File;
import java.io.IOException;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;

public class Antlr4BasicExample implements CompilerEngine {

    @Override
    public void execute(File input, File output, boolean verbose) throws IOException {
        var charStream = CharStreams.fromPath(input.toPath());
        var lexer = new programaLexer(charStream);

        lexer.removeErrorListeners();

        lexer.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int column, String message, RecognitionException error) {
                throw new LexerException(formatarErroLexico(message), line, column);
            }
        });

        // 2. Análise sintática
        var tokens = new CommonTokenStream(lexer);
        var parser = new programaParser(tokens);

        parser.removeErrorListeners();

        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(
                    Recognizer<?, ?> recognizer,
                    Object offendingSymbol,
                    int line,
                    int column,
                    String message,
                    RecognitionException error
            ) {
                throw new SyntaxException(
                        formatarErroSintatico(message),
                        line,
                        column
                );
            }
        });

        ParseTree tree = parser.programa();

        if (tokens.LA(1) != Token.EOF) {

            Token nextToken = tokens.LT(1);

            throw new SyntaxException(
                    "Token inesperado '%s'.".formatted(nextToken.getText()),
                    nextToken.getLine(),
                    nextToken.getCharPositionInLine()
            );
        }

        // 3. Construção da AST
        AstBuilderVisitor astBuilder = new AstBuilderVisitor();

        ProgramNode ast = (ProgramNode) astBuilder.visit(tree);

        // 4. Análise semântica de tipos, escopos e declarações
        VerificadorTipos verificadorTipos = new VerificadorTipos();

        verificadorTipos.verificar(tree);

        // 5. Visualização da AST
        if (verbose) {

            AstVisualizerFrame.show(ast);

            var guiTask = new GuiVizualizerTask(parser, tree);
            guiTask.run();
        }

        // 6. Execução do programa
        Interpreter interpreter = new Interpreter();
        interpreter.executar(ast);
    }

    private String formatarErroLexico(String msg) {

        if (msg == null || msg.isBlank()) {
            return "Erro léxico: caractere ou sequência inválida.";
        }

        String prefixo = "token recognition error at: ";

        if (msg.startsWith(prefixo)) {

            String trecho = msg.substring(prefixo.length()).trim();

            return "Erro léxico: caractere ou sequência inválida "
                    + trecho + ".";
        }

        return "Erro léxico: " + msg;
    }

    private String formatarErroSintatico(String message) {

        if (message == null || message.isBlank()) {
            return "Estrutura sintática inválida.";
        }

        if (message.startsWith("missing ")) {
            String token = message.substring(8).split(" at ")[0];

            return "Esperado " + token + ".";
        }

        if (message.startsWith("extraneous input ")) {
            return "Token inesperado.";
        }

        if (message.startsWith("mismatched input ")) {
            return "Token inesperado. Verifique a estrutura da expressão.";
        }

        if (message.startsWith("no viable alternative")) {
            return "Não foi possível reconhecer esta estrutura.";
        }

        return "Erro na estrutura da expressão.";
    }
}
