package com.uepb.ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class FunctionCallNode extends AstNode {
    private final String functionName;
    private final List<AstNode> arguments;

    public FunctionCallNode(String functionName, List<AstNode> arguments, Token token) {
        super(token);
        this.functionName = functionName;
        this.arguments = arguments;
    }

    public String getFunctionName() {
        return functionName;
    }

    public List<AstNode> getArguments() {
        return arguments;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitFunctionCall(this);
    }
}