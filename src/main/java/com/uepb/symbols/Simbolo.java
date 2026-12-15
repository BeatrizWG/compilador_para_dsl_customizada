package com.uepb.symbols;

public class Simbolo {
    private final String nome;
    private TipoDado tipo;
    private Object valor;
    private boolean inicializada;
    private final int linha;
    private final int coluna;

    public Simbolo(String nome, TipoDado tipo, int linha, int coluna) {
        this(nome, tipo, null, false, linha, coluna);
    }

    public Simbolo(String nome, TipoDado tipo, Object valor, boolean inicializada, int linha, int coluna) {
        this.nome = nome;
        this.tipo = tipo != null ? tipo : TipoDado.UNKNOWN;
        this.valor = valor;
        this.inicializada = inicializada;
        this.linha = linha;
        this.coluna = coluna;
    }

    public String getNome() {
        return nome;
    }

    public TipoDado getTipo() {
        return tipo;
    }

    public void setTipo(TipoDado tipo) {
        this.tipo = tipo != null ? tipo : TipoDado.UNKNOWN;
    }

    public Object getValor() {
        return valor;
    }

    public void setValor(Object valor) {
        this.valor = valor;
        this.inicializada = true;
    }

    public boolean isInicializada() {
        return inicializada;
    }

    public void setInicializada(boolean inicializada) {
        this.inicializada = inicializada;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }
}