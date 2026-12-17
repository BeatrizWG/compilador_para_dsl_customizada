
package com.uepb.cli;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.Callable;

import com.uepb.exceptions.SemanticException;
import com.uepb.exceptions.LexerException;
import com.uepb.exceptions.SyntaxException;
import com.uepb.interfaces.CompilerEngine;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "compilador-antlr",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "Compila arquivos da linguagem Programa usando ANTLR4"
)
public class CompilerCLI implements Callable<Integer> {

    @Option(
            names = {"-i", "--input"},
            description = "O arquivo fonte para compilação",
            required = true
    )
    private File input;

    @Option(
            names = {"-o", "--output"},
            description = "Arquivo de saída (default: out.pcode)"
    )
    private File output = new File("out.pcode");

    @Option(
            names = {"-v", "--verbose"},
            description = "Mostra árvore sintática"
    )
    private boolean verbose = false;

    private final CompilerEngine engine;

    public CompilerCLI(CompilerEngine engine) {
        this.engine = engine;
    }

    @Override
    public Integer call() {
        try {
            engine.execute(input, output, verbose);
            return 0;

        } catch (
                LexerException |
                SyntaxException |
                SemanticException |
                IllegalArgumentException |
                ArithmeticException |
                IOException error
        ) {
            System.err.println(error.getMessage());
            return 1;

        } catch (Exception error) {
            System.err.println("Erro durante a compilação: " + error.getMessage());
            return 1;
        }
    }
}
