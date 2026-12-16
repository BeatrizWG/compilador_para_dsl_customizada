package com.uepb.compiler;

import com.uepb.ast.ProgramNode;
import com.uepb.exceptions.LexerException;
import com.uepb.exceptions.SemanticException;
import com.uepb.gui.AstVisualizerFrame;
import com.uepb.gui.GuiVizualizerTask;
import com.uepb.interfaces.CompilerEngine;
import com.uepb.programaLexer;
import com.uepb.programaParser;
import com.uepb.symbols.TabelaSimbolos;
import java.io.File;
import java.io.IOException;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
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

        var tokens = new CommonTokenStream(lexer);
        var parser = new programaParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int column, String message, RecognitionException error) {
                Token token = offendingSymbol instanceof Token ? (Token) offendingSymbol : null;
                throw new SemanticException(
                        "Erro de sintaxe [%d, %d]: %s".formatted(line, column, message),
                        token
                );
            }
        });

        ParseTree tree = parser.programa();

        if (tokens.LA(1) != Token.EOF) {
            Token nextToken = tokens.LT(1);
            throw new SemanticException(
                    "Erro de sintaxe [%d, %d]: token inesperado '%s'.".formatted(
                            nextToken.getLine(), nextToken.getCharPositionInLine(), nextToken.getText()
                    ),
                    nextToken
            );
        }

        AstBuilderVisitor astBuilder = new AstBuilderVisitor();
        ProgramNode ast = (ProgramNode) astBuilder.visit(tree);

        TabelaSimbolos tabelaSimbolos = new TabelaSimbolos();
        SyntaxScopeVisitor scopeVisitor = new SyntaxScopeVisitor(tabelaSimbolos);
        ast.accept(scopeVisitor);

        if (scopeVisitor.temErros()) {
            throw scopeVisitor.getErros().getFirst();
        }

        if (verbose) {
            AstVisualizerFrame.show(ast);
            var guiTask = new GuiVizualizerTask(parser, tree);
            guiTask.run();
        }
    }

    private String formatarErroLexico(String msg) {
        if (msg == null || msg.isBlank()) {
            return "Erro léxico: caractere ou sequência inválida.";
        }
        String prefixo = "token recognition error at: ";
        if (msg.startsWith(prefixo)) {
            String trecho = msg.substring(prefixo.length()).trim();
            return "Erro léxico: caractere ou sequência inválida " + trecho + ".";
        }
        return "Erro léxico: " + msg;
    }
}