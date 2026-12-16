package com.uepb.compiler;

import com.uepb.ast.*;
import com.uepb.programaBaseVisitor;
import com.uepb.programaParser;
import com.uepb.symbols.TipoDado;
import java.util.ArrayList;
import java.util.List;

public class AstBuilderVisitor extends programaBaseVisitor<AstNode> {

    @Override
    public AstNode visitProgramaPrincipal(programaParser.ProgramaPrincipalContext ctx) {
        List<AstNode> statements = new ArrayList<>();
        for (programaParser.ComandoContext cmd : ctx.comando()) {
            statements.add(visit(cmd));
        }
        return new ProgramNode(statements, ctx.getStart());
    }

    @Override
    public AstNode visitBlocoComandos(programaParser.BlocoComandosContext ctx) {
        List<AstNode> statements = new ArrayList<>();
        for (programaParser.ComandoContext cmd : ctx.comando()) {
            statements.add(visit(cmd));
        }
        return new BlockNode(statements, ctx.getStart());
    }

    @Override
    public AstNode visitDeclaracaoVariavel(programaParser.DeclaracaoVariavelContext ctx) {
        TipoDado tipo = resolverTipo(ctx.tipo());
        String name = ctx.ID().getText();
        AstNode initializer = ctx.expressao() != null ? visit(ctx.expressao()) : null;
        return new VarDeclNode(tipo, name, initializer, ctx.ID().getSymbol());
    }

    @Override
    public AstNode visitAtribuicaoVariavel(programaParser.AtribuicaoVariavelContext ctx) {
        String name = ctx.ID().getText();
        AstNode value = visit(ctx.expressao());
        return new AssignNode(name, value, ctx.ID().getSymbol());
    }

    @Override
    public AstNode visitEstruturaSe(programaParser.EstruturaSeContext ctx) {
        AstNode condition = visit(ctx.expressao());
        BlockNode thenBranch = (BlockNode) visit(ctx.bloco(0));
        BlockNode elseBranch = ctx.bloco().size() > 1 ? (BlockNode) visit(ctx.bloco(1)) : null;
        return new IfNode(condition, thenBranch, elseBranch, ctx.getStart());
    }

    @Override
    public AstNode visitEstruturaEnquanto(programaParser.EstruturaEnquantoContext ctx) {
        AstNode condition = visit(ctx.expressao());
        BlockNode body = (BlockNode) visit(ctx.bloco());
        return new WhileNode(condition, body, ctx.getStart());
    }

    @Override
    public AstNode visitChamadaCalcularMedia(programaParser.ChamadaCalcularMediaContext ctx) {
        List<AstNode> args = new ArrayList<>();
        for (programaParser.ExpressaoContext expr : ctx.expressao()) {
            args.add(visit(expr));
        }
        return new FunctionCallNode(ctx.CALCULAR_MEDIA().getText(), args, ctx.CALCULAR_MEDIA().getSymbol());
    }

    @Override
    public AstNode visitChamadaVerificarAprovacao(programaParser.ChamadaVerificarAprovacaoContext ctx) {
        List<AstNode> args = new ArrayList<>();
        args.add(visit(ctx.expressao()));
        return new FunctionCallNode(ctx.VERIFICAR_APROVACAO().getText(), args, ctx.VERIFICAR_APROVACAO().getSymbol());
    }

    @Override
    public AstNode visitComandoImprimir(programaParser.ComandoImprimirContext ctx) {
        return new PrintNode(visit(ctx.expressao()), ctx.getStart());
    }

    @Override
    public AstNode visitExpressaoParenteses(programaParser.ExpressaoParentesesContext ctx) {
        return visit(ctx.expressao());
    }

    @Override
    public AstNode visitMultiplicativa(programaParser.MultiplicativaContext ctx) {
        return new BinaryNode(visit(ctx.ESQ), ctx.OP.getText(), visit(ctx.DIR), ctx.OP);
    }

    @Override
    public AstNode visitAditiva(programaParser.AditivaContext ctx) {
        return new BinaryNode(visit(ctx.ESQ), ctx.OP.getText(), visit(ctx.DIR), ctx.OP);
    }

    @Override
    public AstNode visitRelacional(programaParser.RelacionalContext ctx) {
        return new BinaryNode(visit(ctx.ESQ), ctx.OP.getText(), visit(ctx.DIR), ctx.OP);
    }

    @Override
    public AstNode visitLogicoE(programaParser.LogicoEContext ctx) {
        return new BinaryNode(visit(ctx.ESQ), ctx.OP.getText(), visit(ctx.DIR), ctx.OP);
    }

    @Override
    public AstNode visitLogicoOu(programaParser.LogicoOuContext ctx) {
        return new BinaryNode(visit(ctx.ESQ), ctx.OP.getText(), visit(ctx.DIR), ctx.OP);
    }

    @Override
    public AstNode visitChamadaFuncaoExpr(programaParser.ChamadaFuncaoExprContext ctx) {
        return visit(ctx.chamadaFuncao());
    }

    @Override
    public AstNode visitLiteralFloat(programaParser.LiteralFloatContext ctx) {
        return new LiteralNode(Double.parseDouble(ctx.FLOAT().getText()), TipoDado.FLOAT, ctx.FLOAT().getSymbol());
    }

    @Override
    public AstNode visitLiteralInt(programaParser.LiteralIntContext ctx) {
        return new LiteralNode(Integer.parseInt(ctx.INT().getText()), TipoDado.INT, ctx.INT().getSymbol());
    }

    @Override
    public AstNode visitLiteralString(programaParser.LiteralStringContext ctx) {
        String raw = ctx.STRING().getText();
        String unquoted = raw.substring(1, raw.length() - 1);
        return new LiteralNode(unquoted, TipoDado.STRING, ctx.STRING().getSymbol());
    }

    @Override
    public AstNode visitVariavel(programaParser.VariavelContext ctx) {
        return new VariableNode(ctx.ID().getText(), ctx.ID().getSymbol());
    }

    private TipoDado resolverTipo(programaParser.TipoContext tipoCtx) {
        if (tipoCtx instanceof programaParser.TipoInteiroContext) {
            return TipoDado.INT;
        }
        if (tipoCtx instanceof programaParser.TipoFlutuanteContext) {
            return TipoDado.FLOAT;
        }
        if (tipoCtx instanceof programaParser.TipoTextoContext) {
            return TipoDado.STRING;
        }
        return TipoDado.UNKNOWN;
    }
}