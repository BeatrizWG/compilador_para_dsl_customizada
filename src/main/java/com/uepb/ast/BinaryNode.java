package com.uepb.ast;

import org.antlr.v4.runtime.Token;

public class BinaryNode extends AstNode {
    private final AstNode left;
    private final String operator;
    private final AstNode right;

    public BinaryNode(AstNode left, String operator, AstNode right, Token token) {
        super(token);
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    public AstNode getLeft() {
        return left;
    }

    public String getOperator() {
        return operator;
    }

    public AstNode getRight() {
        return right;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitBinary(this);
    }
}