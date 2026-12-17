package com.uepb.exceptions;

public class ExecutionException extends RuntimeException {
    private final int linha;

    public ExecutionException(int linha, String mensagem) {
        super("Erro de execucao na linha " + linha + ": " + mensagem);
        this.linha = linha;
    }

    public int getLinha() {
        return linha;
    }
}
