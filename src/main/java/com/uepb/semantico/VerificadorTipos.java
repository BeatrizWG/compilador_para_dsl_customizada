package com.uepb.semantico;

import com.uepb.programaParser;
import com.uepb.programaParser.*;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VerificadorTipos {
    private final Deque<Map<String, TipoDado>> escopos = new ArrayDeque<>();
    private final List<ErroSemantico> erros = new ArrayList<>();

    public boolean temErros() {
        return !erros.isEmpty();
    }

    public List<ErroSemantico> getErros() {
        return erros;
    }

    public void verificar(ParseTree arvore) {
        erros.clear();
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
            atribuicao((AtribuicaoVariavelContext) ((CmdAtribuicaoContext) c).atribuicao());
        } else if (c instanceof CmdCondicionalContext) {
            condicional((EstruturaSeContext) ((CmdCondicionalContext) c).condicional());
        } else if (c instanceof CmdRepeticaoContext) {
            repeticao((EstruturaEnquantoContext) ((CmdRepeticaoContext) c).repeticao());
        } else if (c instanceof CmdChamadaFuncaoContext) {
            chamada(((CmdChamadaFuncaoContext) c).chamadaFuncao());
        } else if (c instanceof CmdImprimirContext) {
            ComandoImprimirContext i = (ComandoImprimirContext) ((CmdImprimirContext) c).imprimir();
            tipo(i.expressao());
        } else if (c instanceof CmdBlocoContext) {
            bloco((BlocoComandosContext) ((CmdBlocoContext) c).bloco());
        }
    }

    private void declaracao(DeclaracaoVariavelContext d) {
        String nome = d.ID().getText();
        TipoDado declarado = TipoDado.deTexto(d.tipo().getText());
        if (d.expressao() != null) {
            TipoDado valor = tipo(d.expressao());
            if (valor != null && !declarado.aceita(valor)) {
                erro(d, "nao e possivel guardar " + valor + " na variavel '" + nome + "' do tipo " + declarado);
            }
        }
        if (escopos.peek().containsKey(nome)) {
            erro(d, "variavel '" + nome + "' ja foi declarada neste escopo");
        } else {
            escopos.peek().put(nome, declarado);
        }
    }

    private void atribuicao(AtribuicaoVariavelContext a) {
        String nome = a.ID().getText();
        TipoDado valor = tipo(a.expressao());
        TipoDado declarado = buscar(nome);
        if (declarado == null) {
            erro(a, "variavel '" + nome + "' nao foi declarada");
        } else if (valor != null && !declarado.aceita(valor)) {
            erro(a, "nao e possivel atribuir " + valor + " a variavel '" + nome + "' do tipo " + declarado);
        }
    }

    private void condicional(EstruturaSeContext c) {
        condicao(c, c.expressao(), "if");
        for (BlocoContext b : c.bloco()) {
            bloco((BlocoComandosContext) b);
        }
    }

    private void repeticao(EstruturaEnquantoContext r) {
        condicao(r, r.expressao(), "while");
        bloco((BlocoComandosContext) r.bloco());
    }

    private void condicao(ParserRuleContext ctx, ExpressaoContext e, String comando) {
        TipoDado t = tipo(e);
        if (t != null && t != TipoDado.BOOLEAN) {
            erro(ctx, "a condicao do " + comando + " deve ser booleana (comparacao, && ou ||), mas e " + t);
        }
    }

    private void bloco(BlocoComandosContext b) {
        escopos.push(new HashMap<>());
        for (ComandoContext c : b.comando()) {
            comando(c);
        }
        escopos.pop();
    }

  

    private TipoDado tipo(ExpressaoContext e) {
        if (e instanceof ExpressaoParentesesContext) {
            return tipo(((ExpressaoParentesesContext) e).expressao());
        }
        if (e instanceof MultiplicativaContext) {
            MultiplicativaContext m = (MultiplicativaContext) e;
            return aritmetica(m, m.OP.getText(), m.ESQ, m.DIR);
        }
        if (e instanceof AditivaContext) {
            AditivaContext a = (AditivaContext) e;
            return aritmetica(a, a.OP.getText(), a.ESQ, a.DIR);
        }
        if (e instanceof RelacionalContext) {
            RelacionalContext r = (RelacionalContext) e;
            return relacional(r, r.OP.getText(), r.ESQ, r.DIR);
        }
        if (e instanceof LogicoEContext) {
            LogicoEContext l = (LogicoEContext) e;
            return logico(l, "&&", l.ESQ, l.DIR);
        }
        if (e instanceof LogicoOuContext) {
            LogicoOuContext l = (LogicoOuContext) e;
            return logico(l, "||", l.ESQ, l.DIR);
        }
        if (e instanceof ChamadaFuncaoExprContext) {
            return chamada(((ChamadaFuncaoExprContext) e).chamadaFuncao());
        }
        if (e instanceof LiteralFloatContext) {
            return TipoDado.FLOAT;
        }
        if (e instanceof LiteralIntContext) {
            return TipoDado.INT;
        }
        if (e instanceof LiteralStringContext) {
            return TipoDado.STRING;
        }
        if (e instanceof VariavelContext) {
            String nome = ((VariavelContext) e).ID().getText();
            TipoDado t = buscar(nome);
            if (t == null) {
                erro(e, "variavel '" + nome + "' nao foi declarada");
            }
            return t;
        }
        return null;
    }

    private TipoDado aritmetica(ParserRuleContext ctx, String op, ExpressaoContext esq, ExpressaoContext dir) {
        TipoDado a = tipo(esq);
        TipoDado b = tipo(dir);
        if (a == null || b == null) {
            return null;
        }
        if (op.equals("+") && a == TipoDado.STRING && b == TipoDado.STRING) {
            return TipoDado.STRING;
        }
        if (a.numerico() && b.numerico()) {
            return (a == TipoDado.FLOAT || b == TipoDado.FLOAT) ? TipoDado.FLOAT : TipoDado.INT;
        }
        erro(ctx, "o operador '" + op + "' nao pode ser aplicado a " + a + " e " + b);
        return null;
    }

    private TipoDado relacional(ParserRuleContext ctx, String op, ExpressaoContext esq, ExpressaoContext dir) {
        TipoDado a = tipo(esq);
        TipoDado b = tipo(dir);
        if (a == null || b == null) {
            return null;
        }
        boolean igualdade = op.equals("==") || op.equals("!=");
        boolean valido = (a.numerico() && b.numerico()) || (igualdade && a == b);
        if (!valido) {
            erro(ctx, "nao e possivel comparar " + a + " com " + b + " usando '" + op + "'");
            return null;
        }
        return TipoDado.BOOLEAN;
    }

    private TipoDado logico(ParserRuleContext ctx, String op, ExpressaoContext esq, ExpressaoContext dir) {
        TipoDado a = tipo(esq);
        TipoDado b = tipo(dir);
        if (a == null || b == null) {
            return null;
        }
        if (a != TipoDado.BOOLEAN || b != TipoDado.BOOLEAN) {
            erro(ctx, "o operador '" + op + "' exige dois valores booleanos, mas recebeu " + a + " e " + b);
            return null;
        }
        return TipoDado.BOOLEAN;
    }

    private TipoDado chamada(ChamadaFuncaoContext f) {
        if (f instanceof ChamadaCalcularMediaContext) {
            ChamadaCalcularMediaContext c = (ChamadaCalcularMediaContext) f;
            for (ExpressaoContext arg : c.expressao()) {
                exigirNumerico(c, arg, "calcular_media");
            }
            return TipoDado.FLOAT;
        }
        ChamadaVerificarAprovacaoContext v = (ChamadaVerificarAprovacaoContext) f;
        exigirNumerico(v, v.expressao(), "verificar_aprovacao");
        return TipoDado.STRING;
    }

    private void exigirNumerico(ParserRuleContext ctx, ExpressaoContext arg, String funcao) {
        TipoDado t = tipo(arg);
        if (t != null && !t.numerico()) {
            erro(ctx, funcao + " espera argumentos numericos (int ou float), mas recebeu " + t);
        }
    }

    

    private TipoDado buscar(String nome) {
        for (Map<String, TipoDado> escopo : escopos) {
            TipoDado t = escopo.get(nome);
            if (t != null) {
                return t;
            }
        }
        return null;
    }

    private void erro(ParserRuleContext ctx, String mensagem) {
        erros.add(new ErroSemantico(ctx.getStart().getLine(), mensagem));
    }
}
