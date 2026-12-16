package com.uepb.ast;

import org.antlr.v4.runtime.Token;

public class UnaryNode extends AstNode {
    private final String operator;
    private final AstNode operand;

    public UnaryNode(String operator, AstNode operand, Token token) {
        super(token);
        this.operator = operator;
        this.operand = operand;
    }

    public String getOperator() {
        return operator;
    }

    public AstNode getOperand() {
        return operand;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitUnary(this);
    }
}