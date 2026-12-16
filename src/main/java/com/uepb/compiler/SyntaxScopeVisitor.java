package com.uepb.compiler;

import com.uepb.ast.*;
import com.uepb.exceptions.SemanticException;
import com.uepb.symbols.Simbolo;
import com.uepb.symbols.TabelaSimbolos;
import java.util.ArrayList;
import java.util.List;

public class SyntaxScopeVisitor implements AstVisitor<Void> {

    private final TabelaSimbolos tabelaSimbolos;
    private final List<SemanticException> erros = new ArrayList<>();

    public SyntaxScopeVisitor(TabelaSimbolos tabelaSimbolos) {
        this.tabelaSimbolos = tabelaSimbolos;
    }

    public List<SemanticException> getErros() {
        return erros;
    }

    public boolean temErros() {
        return !erros.isEmpty();
    }

    private void registrarErro(SemanticException ex) {
        erros.add(ex);
    }

    private void visitarSeNaoNulo(AstNode node) {
        if (node != null) {
            node.accept(this);
        }
    }

    @Override
    public Void visitProgram(ProgramNode node) {
        System.out.println("AST construIda com " + node.getStatements().size() + " comando(s) de topo.");
        for (AstNode stmt : node.getStatements()) {
            visitarSeNaoNulo(stmt);
        }
        return null;
    }

    @Override
    public Void visitBlock(BlockNode node) {
        tabelaSimbolos.entrarEscopo();
        try {
            for (AstNode stmt : node.getStatements()) {
                visitarSeNaoNulo(stmt);
            }
            return null;
        } finally {
            tabelaSimbolos.sairEscopo();
        }
    }

    @Override
    public Void visitVarDecl(VarDeclNode node) {
        boolean inicializada = node.getInitializer() != null;
        visitarSeNaoNulo(node.getInitializer());

        try {
            tabelaSimbolos.declarar(node.getName(), node.getDeclaredType(), inicializada, node.getToken());
        } catch (SemanticException ex) {
            registrarErro(ex);
        }
        return null;
    }

    @Override
    public Void visitAssign(AssignNode node) {
        try {
            Simbolo simbolo = tabelaSimbolos.buscar(node.getName(), node.getToken());
            simbolo.setInicializada(true);
        } catch (SemanticException ex) {
            registrarErro(ex);
        }

        visitarSeNaoNulo(node.getValue());
        return null;
    }

    @Override
    public Void visitIf(IfNode node) {
        visitarSeNaoNulo(node.getCondition());
        visitarSeNaoNulo(node.getThenBranch());
        visitarSeNaoNulo(node.getElseBranch());
        return null;
    }

    @Override
    public Void visitWhile(WhileNode node) {
        visitarSeNaoNulo(node.getCondition());
        visitarSeNaoNulo(node.getBody());
        return null;
    }

    @Override
    public Void visitFunctionCall(FunctionCallNode node) {
        for (AstNode arg : node.getArguments()) {
            visitarSeNaoNulo(arg);
        }
        return null;
    }

    @Override
    public Void visitPrint(PrintNode node) {
        visitarSeNaoNulo(node.getExpression());
        return null;
    }

    @Override
    public Void visitUnary(UnaryNode node) {
        visitarSeNaoNulo(node.getOperand());
        return null;
    }

    @Override
    public Void visitBinary(BinaryNode node) {
        visitarSeNaoNulo(node.getLeft());
        visitarSeNaoNulo(node.getRight());
        return null;
    }

    @Override
    public Void visitLiteral(LiteralNode node) {
        return null;
    }

    @Override
    public Void visitVariable(VariableNode node) {
        try {
            tabelaSimbolos.buscar(node.getName(), node.getToken());
        } catch (SemanticException ex) {
            registrarErro(ex);
        }
        return null;
    }
}