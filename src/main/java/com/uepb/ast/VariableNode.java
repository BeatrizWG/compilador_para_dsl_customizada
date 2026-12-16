package com.uepb.ast;

import org.antlr.v4.runtime.Token;

public class VariableNode extends AstNode {
    private final String name;

    public VariableNode(String name, Token token) {
        super(token);
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitVariable(this);
    }
}