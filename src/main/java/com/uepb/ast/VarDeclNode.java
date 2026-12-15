package com.uepb.ast;

import com.uepb.symbols.TipoDado;
import org.antlr.v4.runtime.Token;

public class VarDeclNode extends AstNode {
    private final TipoDado declaredType;
    private final String name;
    private final AstNode initializer; // pode ser null quando não há '='

    public VarDeclNode(TipoDado declaredType, String name, AstNode initializer, Token token) {
        super(token);
        this.declaredType = declaredType;
        this.name = name;
        this.initializer = initializer;
    }

    public TipoDado getDeclaredType() {
        return declaredType;
    }

    public String getName() {
        return name;
    }

    public AstNode getInitializer() {
        return initializer;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitVarDecl(this);
    }
}