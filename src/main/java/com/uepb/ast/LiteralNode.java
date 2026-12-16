package com.uepb.ast;

import com.uepb.symbols.TipoDado;
import org.antlr.v4.runtime.Token;

public class LiteralNode extends AstNode {
    private final Object value;
    private final TipoDado type;

    public LiteralNode(Object value, TipoDado type, Token token) {
        super(token);
        this.value = value;
        this.type = type;
    }

    public Object getValue() {
        return value;
    }

    public TipoDado getType() {
        return type;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitLiteral(this);
    }
}