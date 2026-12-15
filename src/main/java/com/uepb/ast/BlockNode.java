package com.uepb.ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class BlockNode extends AstNode {
    private final List<AstNode> statements;

    public BlockNode(List<AstNode> statements, Token token) {
        super(token);
        this.statements = statements;
    }

    public List<AstNode> getStatements() {
        return statements;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitBlock(this);
    }
}