package com.uepb.ast;

public interface AstVisitor<R> {
    R visitProgram(ProgramNode node);
    R visitBlock(BlockNode node);
    R visitVarDecl(VarDeclNode node);
    R visitAssign(AssignNode node);
    R visitIf(IfNode node);
    R visitWhile(WhileNode node);
    R visitFunctionCall(FunctionCallNode node);
    R visitPrint(PrintNode node);
    R visitUnary(UnaryNode node);
    R visitBinary(BinaryNode node);
    R visitLiteral(LiteralNode node);
    R visitVariable(VariableNode node);
}