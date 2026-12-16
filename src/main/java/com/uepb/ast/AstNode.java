package com.uepb.ast;

import org.antlr.v4.runtime.Token;

public abstract class AstNode {
    private final Token token;

    protected AstNode(Token token) {
        this.token = token;
    }

    public Token getToken() {
        return token;
    }

    public int getLine() {
        return token != null ? token.getLine() : -1;
    }

    public int getColumn() {
        return token != null ? token.getCharPositionInLine() : -1;
    }

    public abstract <R> R accept(AstVisitor<R> visitor);
}