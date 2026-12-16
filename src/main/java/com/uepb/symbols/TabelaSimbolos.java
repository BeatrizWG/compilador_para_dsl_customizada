package com.uepb.symbols;

import com.uepb.exceptions.SemanticException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import org.antlr.v4.runtime.Token;

public class TabelaSimbolos {
    private final Deque<Map<String, Simbolo>> escopos = new ArrayDeque<>();
    public TabelaSimbolos() {
        entrarEscopo();
    }

    public void entrarEscopo() {
        escopos.push(new HashMap<>());
    }

    public void sairEscopo() {
        if (escopos.size() > 1) {
            escopos.pop();
        }
    }

    public boolean existeNoEscopoAtual(String nome) {
        Map<String, Simbolo> atual = escopos.peek();
        return atual != null && atual.containsKey(nome);
    }

    public Simbolo declarar(String nome, TipoDado tipo, Token token) {
        return declarar(nome, tipo, false, token);
    }

    public Simbolo declarar(String nome, TipoDado tipo, boolean inicializada, Token token) {
        Map<String, Simbolo> atual = escopos.peek();
        if (atual == null) {
            throw new SemanticException("Nenhum escopo ativo para declarar '" + nome + "'.", token);
        }

        if (atual.containsKey(nome)) {
            throw new SemanticException(
                    "Variavel '" + nome + "' ja foi declarada neste escopo.",
                    token
            );
        }

        int linha = token != null ? token.getLine() : -1;
        int coluna = token != null ? token.getCharPositionInLine() : -1;
        Simbolo simbolo = new Simbolo(nome, tipo, null, inicializada, linha, coluna);
        atual.put(nome, simbolo);
        return simbolo;
    }

    public Simbolo buscar(String nome, Token token) {
        for (Map<String, Simbolo> escopo : escopos) {
            if (escopo.containsKey(nome)) {
                return escopo.get(nome);
            }
        }
        throw new SemanticException(
                "Variavel '" + nome + "' nao foi declarada.",
                token
        );
    }
}