package com.uepb.semantico;

public enum TipoDado {
    INT("int"), FLOAT("float"), STRING("string"), BOOLEAN("boolean");

    private final String nome;

    TipoDado(String nome) {
        this.nome = nome;
    }

    public boolean numerico() {
        return this == INT || this == FLOAT;
    }

   
    public boolean aceita(TipoDado origem) {
        return this == origem || (this == FLOAT && origem == INT);
    }

    public static TipoDado deTexto(String texto) {
        switch (texto) {
            case "int": return INT;
            case "float": return FLOAT;
            default: return STRING;
        }
    }

    @Override
    public String toString() {
        return nome;
    }
}
