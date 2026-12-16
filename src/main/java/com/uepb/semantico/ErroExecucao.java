package com.uepb.semantico;

public class ErroExecucao extends RuntimeException {
    private final int linha;

    public ErroExecucao(int linha, String mensagem) {
        super("Erro de execucao na linha " + linha + ": " + mensagem);
        this.linha = linha;
    }

    public int getLinha() {
        return linha;
    }
}
