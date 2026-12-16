package com.uepb.ast;

import org.antlr.v4.runtime.Token;

public class IfNode extends AstNode {
    private final AstNode condition;
    private final BlockNode thenBranch;
    private final BlockNode elseBranch; // pode ser null

    public IfNode(AstNode condition, BlockNode thenBranch, BlockNode elseBranch, Token token) {
        super(token);
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }

    public AstNode getCondition() {
        return condition;
    }

    public BlockNode getThenBranch() {
        return thenBranch;
    }

    public BlockNode getElseBranch() {
        return elseBranch;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitIf(this);
    }
}