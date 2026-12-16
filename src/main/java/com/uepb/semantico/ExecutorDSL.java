package com.uepb.semantico;

import com.uepb.programaLexer;
import com.uepb.programaParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.PrintStream;

public final class ExecutorDSL {
    private ExecutorDSL() {
    }

    public static void executar(String codigo, PrintStream saida) {
        programaLexer lexer = new programaLexer(CharStreams.fromString(codigo));
        programaParser parser = new programaParser(new CommonTokenStream(lexer));
        ParseTree arvore = parser.programa();
        if (parser.getNumberOfSyntaxErrors() > 0) {
            throw new IllegalArgumentException("erro sintatico no programa de teste");
        }
        VerificadorTipos verificador = new VerificadorTipos();
        verificador.verificar(arvore);
        if (verificador.temErros()) {
            throw verificador.getErros().get(0);
        }
        new Interpretador(saida).executar(arvore);
    }
}
