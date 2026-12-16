package com.uepb.semantico;

public class ErroSemantico extends RuntimeException {
    private final int linha;

    public ErroSemantico(int linha, String mensagem) {
        super("Erro semantico na linha " + linha + ": " + mensagem);
        this.linha = linha;
    }

    public int getLinha() {
        return linha;
    }
}
