package com.uepb.ast;

import org.antlr.v4.runtime.Token;

public class AssignNode extends AstNode {
    private final String name;
    private final AstNode value;

    public AssignNode(String name, AstNode value, Token token) {
        super(token);
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public AstNode getValue() {
        return value;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitAssign(this);
    }
}