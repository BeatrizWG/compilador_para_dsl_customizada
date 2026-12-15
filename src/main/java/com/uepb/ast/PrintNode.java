package com.uepb.ast;

import org.antlr.v4.runtime.Token;

public class PrintNode extends AstNode {
    private final AstNode expression;

    public PrintNode(AstNode expression, Token token) {
        super(token);
        this.expression = expression;
    }

    public AstNode getExpression() {
        return expression;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitPrint(this);
    }
}