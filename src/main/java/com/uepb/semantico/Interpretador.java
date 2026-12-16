package com.uepb.semantico;

import com.uepb.programaParser;
import com.uepb.programaParser.*;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class Interpretador {
    private static final long LIMITE_ITERACOES = 1_000_000L;

    private static class Var {
        final TipoDado tipo;
        Object valor;

        Var(TipoDado tipo, Object valor) {
            this.tipo = tipo;
            this.valor = valor;
        }
    }

    private final Deque<Map<String, Var>> escopos = new ArrayDeque<>();
    private final PrintStream saida;

    public Interpretador(PrintStream saida) {
        this.saida = saida;
    }

    public void executar(ParseTree arvore) {
        escopos.clear();
        escopos.push(new HashMap<>());
        if (arvore instanceof ProgramaPrincipalContext) {
            for (ComandoContext c : ((ProgramaPrincipalContext) arvore).comando()) {
                comando(c);
            }
        }
    }

    

    private void comando(ComandoContext c) {
        if (c instanceof CmdDeclaracaoContext) {
            declaracao((DeclaracaoVariavelContext) ((CmdDeclaracaoContext) c).declaracao());
        } else if (c instanceof CmdAtribuicaoContext) {
            AtribuicaoVariavelContext a = (AtribuicaoVariavelContext) ((CmdAtribuicaoContext) c).atribuicao();
            Var v = buscar(a.ID().getText(), a);
            v.valor = converter(avaliar(a.expressao()), v.tipo);
        } else if (c instanceof CmdCondicionalContext) {
            EstruturaSeContext s = (EstruturaSeContext) ((CmdCondicionalContext) c).condicional();
            if ((Boolean) avaliar(s.expressao())) {
                bloco((BlocoComandosContext) s.bloco(0));
            } else if (s.bloco().size() > 1) {
                bloco((BlocoComandosContext) s.bloco(1));
            }
        } else if (c instanceof CmdRepeticaoContext) {
            EstruturaEnquantoContext w = (EstruturaEnquantoContext) ((CmdRepeticaoContext) c).repeticao();
            long iteracoes = 0;
            while ((Boolean) avaliar(w.expressao())) {
                if (++iteracoes > LIMITE_ITERACOES) {
                    throw new ErroExecucao(w.getStart().getLine(), "o laco while passou de " + LIMITE_ITERACOES + " iteracoes (possivel laco infinito)");
                }
                bloco((BlocoComandosContext) w.bloco());
            }
        } else if (c instanceof CmdChamadaFuncaoContext) {
           
            saida.println(formatar(chamada(((CmdChamadaFuncaoContext) c).chamadaFuncao())));
        } else if (c instanceof CmdImprimirContext) {
            ComandoImprimirContext i = (ComandoImprimirContext) ((CmdImprimirContext) c).imprimir();
            saida.println(formatar(avaliar(i.expressao())));
        } else if (c instanceof CmdBlocoContext) {
            bloco((BlocoComandosContext) ((CmdBlocoContext) c).bloco());
        }
    }

    private void declaracao(DeclaracaoVariavelContext d) {
        TipoDado tipo = TipoDado.deTexto(d.tipo().getText());
        Object valor;
        if (d.expressao() != null) {
            valor = converter(avaliar(d.expressao()), tipo);
        } else if (tipo == TipoDado.INT) {
            valor = Long.valueOf(0L);
        } else if (tipo == TipoDado.FLOAT) {
            valor = Double.valueOf(0.0);
        } else {
            valor = "";
        }
        escopos.peek().put(d.ID().getText(), new Var(tipo, valor));
    }

    private void bloco(BlocoComandosContext b) {
        escopos.push(new HashMap<>());
        try {
            for (ComandoContext c : b.comando()) {
                comando(c);
            }
        } finally {
            escopos.pop();
        }
    }

   

    private Object avaliar(ExpressaoContext e) {
        if (e instanceof ExpressaoParentesesContext) {
            return avaliar(((ExpressaoParentesesContext) e).expressao());
        }
        if (e instanceof MultiplicativaContext) {
            MultiplicativaContext m = (MultiplicativaContext) e;
            return aritmetica(m, m.OP.getText(), avaliar(m.ESQ), avaliar(m.DIR));
        }
        if (e instanceof AditivaContext) {
            AditivaContext a = (AditivaContext) e;
            return aritmetica(a, a.OP.getText(), avaliar(a.ESQ), avaliar(a.DIR));
        }
        if (e instanceof RelacionalContext) {
            RelacionalContext r = (RelacionalContext) e;
            return relacional(r.OP.getText(), avaliar(r.ESQ), avaliar(r.DIR));
        }
        if (e instanceof LogicoEContext) {
            LogicoEContext l = (LogicoEContext) e;
            if (!((Boolean) avaliar(l.ESQ))) {
                return Boolean.FALSE;
            }
            return avaliar(l.DIR);
        }
        if (e instanceof LogicoOuContext) {
            LogicoOuContext l = (LogicoOuContext) e;
            if ((Boolean) avaliar(l.ESQ)) {
                return Boolean.TRUE;
            }
            return avaliar(l.DIR);
        }
        if (e instanceof ChamadaFuncaoExprContext) {
            return chamada(((ChamadaFuncaoExprContext) e).chamadaFuncao());
        }
        if (e instanceof LiteralFloatContext) {
            return Double.valueOf(Double.parseDouble(e.getText()));
        }
        if (e instanceof LiteralIntContext) {
            try {
                return Long.valueOf(Long.parseLong(e.getText()));
            } catch (NumberFormatException ex) {
                throw new ErroExecucao(e.getStart().getLine(), "numero inteiro grande demais: " + e.getText());
            }
        }
        if (e instanceof LiteralStringContext) {
            String texto = e.getText();
            return texto.substring(1, texto.length() - 1);
        }
        if (e instanceof VariavelContext) {
            return buscar(((VariavelContext) e).ID().getText(), e).valor;
        }
        throw new ErroExecucao(e.getStart().getLine(), "expressao nao suportada");
    }

    private Object aritmetica(ParserRuleContext ctx, String op, Object a, Object b) {
        int linha = ctx.getStart().getLine();
        if (a instanceof String && b instanceof String) {
            return (String) a + (String) b;
        }
        if (a instanceof Double || b instanceof Double) {
            double x = ((Number) a).doubleValue();
            double y = ((Number) b).doubleValue();
            switch (op) {
                case "+": return Double.valueOf(x + y);
                case "-": return Double.valueOf(x - y);
                case "*": return Double.valueOf(x * y);
                default:
                    if (y == 0.0) {
                        throw new ErroExecucao(linha, "divisao por zero");
                    }
                    return Double.valueOf(x / y);
            }
        }
        long x = (Long) a;
        long y = (Long) b;
        switch (op) {
            case "+": return Long.valueOf(x + y);
            case "-": return Long.valueOf(x - y);
            case "*": return Long.valueOf(x * y);
            default:
                if (y == 0L) {
                    throw new ErroExecucao(linha, "divisao por zero");
                }
                return Long.valueOf(x / y);
        }
    }

    private Object relacional(String op, Object a, Object b) {
        if (a instanceof Number && b instanceof Number) {
            int c;
            if (a instanceof Long && b instanceof Long) {
                c = Long.compare((Long) a, (Long) b);
            } else {
                c = Double.compare(((Number) a).doubleValue(), ((Number) b).doubleValue());
            }
            switch (op) {
                case "<": return Boolean.valueOf(c < 0);
                case ">": return Boolean.valueOf(c > 0);
                case "<=": return Boolean.valueOf(c <= 0);
                case ">=": return Boolean.valueOf(c >= 0);
                case "==": return Boolean.valueOf(c == 0);
                default: return Boolean.valueOf(c != 0);
            }
        }
        boolean igual = a.equals(b);
        return Boolean.valueOf(op.equals("==") ? igual : !igual);
    }

    private Object chamada(ChamadaFuncaoContext f) {
        if (f instanceof ChamadaCalcularMediaContext) {
            ChamadaCalcularMediaContext c = (ChamadaCalcularMediaContext) f;
            double a = ((Number) avaliar(c.expressao(0))).doubleValue();
            double b = ((Number) avaliar(c.expressao(1))).doubleValue();
            return Double.valueOf(ComandosDominio.calcularMedia(a, b));
        }
        ChamadaVerificarAprovacaoContext v = (ChamadaVerificarAprovacaoContext) f;
        double nota = ((Number) avaliar(v.expressao())).doubleValue();
        return ComandosDominio.verificarAprovacao(nota);
    }


    private Object converter(Object valor, TipoDado destino) {
        if (destino == TipoDado.FLOAT && valor instanceof Long) {
            return Double.valueOf(((Long) valor).doubleValue());
        }
        return valor;
    }

    private String formatar(Object valor) {
        return String.valueOf(valor);
    }

    private Var buscar(String nome, ParserRuleContext ctx) {
        for (Map<String, Var> escopo : escopos) {
            Var v = escopo.get(nome);
            if (v != null) {
                return v;
            }
        }
        throw new ErroExecucao(ctx.getStart().getLine(), "variavel '" + nome + "' nao existe");
    }
}
