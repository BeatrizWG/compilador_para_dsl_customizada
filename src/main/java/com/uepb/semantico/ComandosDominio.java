package com.uepb.semantico;

public final class ComandosDominio {
    public static final double NOTA_APROVACAO = 7.0;
    public static final double NOTA_REPROVACAO_DIRETA = 4.0;

    private ComandosDominio() {
    }

    public static double calcularMedia(double a, double b) {
        return (a + b) / 2.0;
    }

    public static String verificarAprovacao(double media) {
        if (media >= NOTA_APROVACAO) {
            return "Aprovado";
        }
        if (media < NOTA_REPROVACAO_DIRETA) {
            return "Reprovado";
        }
        return "Prova final";
    }
}
