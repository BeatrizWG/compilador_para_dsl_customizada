package com.uepb;

import java.io.File;
import java.io.IOException;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

import com.uepb.exceptions.LexerException;

public class LexerTest {

    public CommonTokenStream testarAnaliseLexica(File input) throws IOException {
        if (input == null || !input.exists()) {
            throw new IllegalArgumentException("Arquivo de entrada não encontrado: " + input);
        }

        var charStream = CharStreams.fromPath(input.toPath());
        var lexer = new programaLexer(charStream);

        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int column, String message, RecognitionException error) {
                throw new LexerException("Erro léxico: " + message, line, column);
            }
        });

        var tokens = new CommonTokenStream(lexer);
        tokens.fill();

        System.out.println("=== Análise Léxica: " + input.getPath() + " ===");
        for (Token token : tokens.getTokens()) {
            if (token.getType() != Token.EOF) {
                String nomeToken = lexer.getVocabulary().getSymbolicName(token.getType());
                System.out.printf("Linha %d:%d -> [%s] '%s'%n",
                        token.getLine(),
                        token.getCharPositionInLine(),
                        nomeToken,
                        token.getText());
            }
        }
        System.out.println("Análise léxica concluída. Total de tokens: " + tokens.getTokens().size());

        return tokens;
    }

    public static void main(String[] args) {
        LexerTest lexerTest = new LexerTest();
//        File arquivo = new File("tests/erro_lexico.expr");
        File arquivo = new File("tests/teste_valido.expr");
        try {
            lexerTest.testarAnaliseLexica(arquivo);
        } catch (LexerException e) {
            System.err.println(e.getMessage());
        } catch (Exception e) {
            System.err.println("Erro ao executar análise léxica: " + e.getMessage());
        }
    }
}