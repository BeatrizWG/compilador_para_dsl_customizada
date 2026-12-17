
package com.uepb.symbols;

import com.uepb.programaParser.*;
import com.uepb.exceptions.SemanticException;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;

public class VerificadorTipos {

    private TabelaSimbolos tabela;
    private boolean temErros;

    public boolean temErros() {
        return temErros;
    }

    public void verificar(ParseTree arvore) {
        temErros = false;
        tabela = new TabelaSimbolos();

        if (arvore instanceof ProgramaPrincipalContext) {
            ProgramaPrincipalContext programa =
                    (ProgramaPrincipalContext) arvore;

            for (ComandoContext c : programa.comando()) {
                comando(c);
            }
        }
    }

    private void comando(ComandoContext c) {

        if (c instanceof CmdDeclaracaoContext) {
            declaracao(
                    (DeclaracaoVariavelContext)
                            ((CmdDeclaracaoContext) c).declaracao()
            );

        } else if (c instanceof CmdAtribuicaoContext) {
            atribuicao(
                    (AtribuicaoVariavelContext)
                            ((CmdAtribuicaoContext) c).atribuicao()
            );

        } else if (c instanceof CmdCondicionalContext) {
            condicional(
                    (EstruturaSeContext)
                            ((CmdCondicionalContext) c).condicional()
            );

        } else if (c instanceof CmdRepeticaoContext) {
            repeticao(
                    (EstruturaEnquantoContext)
                            ((CmdRepeticaoContext) c).repeticao()
            );

        } else if (c instanceof CmdChamadaFuncaoContext) {
            chamada(
                    ((CmdChamadaFuncaoContext) c).chamadaFuncao()
            );

        } else if (c instanceof CmdImprimirContext) {
            ComandoImprimirContext imprimir =
                    (ComandoImprimirContext)
                            ((CmdImprimirContext) c).imprimir();

            tipo(imprimir.expressao());

        } else if (c instanceof CmdBlocoContext) {
            bloco(
                    (BlocoComandosContext)
                            ((CmdBlocoContext) c).bloco()
            );
        }
    }

    private void declaracao(DeclaracaoVariavelContext d) {

        String nome = d.ID().getText();
        TipoDado declarado = TipoDado.deTexto(d.tipo().getText());

        if (tabela.existeNoEscopoAtual(nome)) {
            erro(d, "variavel '" + nome +
                    "' ja foi declarada neste escopo.");
        }

        boolean inicializada = false;

        if (d.expressao() != null) {
            TipoDado valor = tipo(d.expressao());

            if (declarado.aceita(valor)) {
                inicializada = true;
            } else {
                erro(d, "nao e possivel guardar " + valor +
                        " na variavel '" + nome +
                        "' do tipo " + declarado + ".");
            }
        }

        tabela.declarar(
                nome,
                declarado,
                inicializada,
                d.ID().getSymbol()
        );
    }

    private void atribuicao(AtribuicaoVariavelContext a) {

        String nome = a.ID().getText();

        Simbolo simbolo = buscar(nome, a);

        TipoDado valor = tipo(a.expressao());

        TipoDado declarado = simbolo.getTipo();

        if (!declarado.aceita(valor)) {
            erro(a, "nao e possivel atribuir " + valor +
                    " a variavel '" + nome +
                    "' do tipo " + declarado + ".");
        }

        simbolo.setValor(null);
        simbolo.setInicializada(true);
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

    private void condicao(
            ParserRuleContext ctx,
            ExpressaoContext e,
            String comando) {

        TipoDado t = tipo(e);

        if (t != TipoDado.BOOLEAN) {
            erro(ctx, "a condicao do " + comando +
                    " deve ser booleana, mas recebeu " + t + ".");
        }
    }

    private void bloco(BlocoComandosContext b) {

        tabela.entrarEscopo();

        try {
            for (ComandoContext c : b.comando()) {
                comando(c);
            }
        } finally {
            tabela.sairEscopo();
        }
    }

    private TipoDado tipo(ExpressaoContext e) {

        if (e instanceof ExpressaoParentesesContext) {
            return tipo(
                    ((ExpressaoParentesesContext) e).expressao()
            );
        }

        if (e instanceof MultiplicativaContext) {
            MultiplicativaContext m = (MultiplicativaContext) e;

            return aritmetica(
                    m,
                    m.OP.getText(),
                    m.ESQ,
                    m.DIR
            );
        }

        if (e instanceof AditivaContext) {
            AditivaContext a = (AditivaContext) e;

            return aritmetica(
                    a,
                    a.OP.getText(),
                    a.ESQ,
                    a.DIR
            );
        }

        if (e instanceof RelacionalContext) {
            RelacionalContext r = (RelacionalContext) e;

            return relacional(
                    r,
                    r.OP.getText(),
                    r.ESQ,
                    r.DIR
            );
        }

        if (e instanceof LogicoEContext) {
            LogicoEContext l = (LogicoEContext) e;

            return logico(
                    l,
                    "&&",
                    l.ESQ,
                    l.DIR
            );
        }

        if (e instanceof LogicoOuContext) {
            LogicoOuContext l = (LogicoOuContext) e;

            return logico(
                    l,
                    "||",
                    l.ESQ,
                    l.DIR
            );
        }

        if (e instanceof ChamadaFuncaoExprContext) {
            return chamada(
                    ((ChamadaFuncaoExprContext) e).chamadaFuncao()
            );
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

            Simbolo simbolo = buscar(nome, e);

            if (!simbolo.isInicializada()) {
                erro(e, "variavel '" + nome +
                        "' utilizada sem inicializacao.");
            }

            return simbolo.getTipo();
        }

        return TipoDado.UNKNOWN;
    }

    private TipoDado aritmetica(
            ParserRuleContext ctx,
            String op,
            ExpressaoContext esq,
            ExpressaoContext dir) {

        TipoDado a = tipo(esq);
        TipoDado b = tipo(dir);

        if (op.equals("+") &&
                a == TipoDado.STRING &&
                b == TipoDado.STRING) {

            return TipoDado.STRING;
        }

        if (a.numerico() && b.numerico()) {

            if (a == TipoDado.FLOAT || b == TipoDado.FLOAT) {
                return TipoDado.FLOAT;
            }

            return TipoDado.INT;
        }

        erro(ctx, "o operador '" + op +
                "' nao pode ser aplicado a " + a +
                " e " + b + ".");

        return TipoDado.UNKNOWN;
    }

    private TipoDado relacional(
            ParserRuleContext ctx,
            String op,
            ExpressaoContext esq,
            ExpressaoContext dir) {

        TipoDado a = tipo(esq);
        TipoDado b = tipo(dir);

        boolean igualdade =
                op.equals("==") || op.equals("!=");

        boolean valido =
                (a.numerico() && b.numerico()) ||
                        (igualdade && a == b);

        if (!valido) {
            erro(ctx, "nao e possivel comparar " +
                    a + " com " + b +
                    " usando '" + op + "'.");
        }

        return TipoDado.BOOLEAN;
    }

    private TipoDado logico(
            ParserRuleContext ctx,
            String op,
            ExpressaoContext esq,
            ExpressaoContext dir) {

        TipoDado a = tipo(esq);
        TipoDado b = tipo(dir);

        if (a != TipoDado.BOOLEAN ||
                b != TipoDado.BOOLEAN) {

            erro(ctx, "o operador '" + op +
                    "' exige dois valores booleanos, mas recebeu " +
                    a + " e " + b + ".");
        }

        return TipoDado.BOOLEAN;
    }

    private TipoDado chamada(ChamadaFuncaoContext f) {

        if (f instanceof ChamadaCalcularMediaContext) {

            ChamadaCalcularMediaContext c =
                    (ChamadaCalcularMediaContext) f;

            for (ExpressaoContext arg : c.expressao()) {
                exigirNumerico(arg, "calcular_media");
            }

            return TipoDado.FLOAT;
        }

        if (f instanceof ChamadaVerificarAprovacaoContext) {

            ChamadaVerificarAprovacaoContext v =
                    (ChamadaVerificarAprovacaoContext) f;

            exigirNumerico(
                    v.expressao(),
                    "verificar_aprovacao"
            );

            return TipoDado.STRING;
        }

        return TipoDado.UNKNOWN;
    }

    private void exigirNumerico(
            ExpressaoContext arg,
            String funcao) {

        TipoDado t = tipo(arg);

        if (!t.numerico()) {
            erro(arg, funcao +
                    " espera argumentos numericos (int ou float), mas recebeu " +
                    t + ".");
        }
    }

    private Simbolo buscar(
            String nome,
            ParserRuleContext ctx) {

        try {
            return tabela.buscar(nome, ctx.getStart());

        } catch (SemanticException ex) {

            erro(ctx, "variavel '" + nome +
                    "' nao foi declarada.");

            return null;
        }
    }

    private void erro(
            ParserRuleContext ctx,
            String mensagem) {

        temErros = true;

        throw new SemanticException(
                mensagem,
                ctx.getStart()
        );
    }
}
