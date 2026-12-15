package com.uepb.ast;

import org.antlr.v4.runtime.Token;

public class WhileNode extends AstNode {
    private final AstNode condition;
    private final BlockNode body;

    public WhileNode(AstNode condition, BlockNode body, Token token) {
        super(token);
        this.condition = condition;
        this.body = body;
    }

    public AstNode getCondition() {
        return condition;
    }

    public BlockNode getBody() {
        return body;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitWhile(this);
    }
}