
package com.uepb.symbols;

public enum TipoDado {

    INT("int"),
    FLOAT("float"),
    STRING("string"),
    BOOLEAN("boolean"),
    UNKNOWN("unknown");

    private final String nome;

    TipoDado(String nome) {
        this.nome = nome;
    }

    public boolean numerico() {
        return this == INT || this == FLOAT;
    }

    public boolean aceita(TipoDado origem) {
        if (origem == null || this == UNKNOWN || origem == UNKNOWN) {
            return false;
        }

        return this == origem ||
                (this == FLOAT && origem == INT);
    }

    public static TipoDado deTexto(String texto) {
        switch (texto) {
            case "int":
                return INT;
            case "float":
                return FLOAT;
            case "string":
                return STRING;
            case "boolean":
                return BOOLEAN;
            default:
                throw new IllegalArgumentException(
                        "Tipo desconhecido: " + texto
                );
        }
    }

    @Override
    public String toString() {
        return nome;
    }
}
