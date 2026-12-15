package com.uepb.ast;

import javax.swing.tree.DefaultMutableTreeNode;

public class AstTreeBuilderVisitor implements AstVisitor<DefaultMutableTreeNode> {

    public DefaultMutableTreeNode build(AstNode root) {
        return root != null ? root.accept(this) : new DefaultMutableTreeNode("null");
    }

    private void addChild(DefaultMutableTreeNode parent, AstNode child) {
        if (child != null) {
            parent.add(child.accept(this));
        }
    }

    @Override
    public DefaultMutableTreeNode visitProgram(ProgramNode node) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Program (linha " + node.getLine() + ")");
        for (AstNode stmt : node.getStatements()) {
            addChild(root, stmt);
        }
        return root;
    }

    @Override
    public DefaultMutableTreeNode visitBlock(BlockNode node) {
        DefaultMutableTreeNode blockNode = new DefaultMutableTreeNode("Block (linha " + node.getLine() + ")");
        for (AstNode stmt : node.getStatements()) {
            addChild(blockNode, stmt);
        }
        return blockNode;
    }

    @Override
    public DefaultMutableTreeNode visitVarDecl(VarDeclNode node) {
        String tipoLabel = node.getDeclaredType() != null ? " [" + node.getDeclaredType() + "]" : "";
        DefaultMutableTreeNode declNode = new DefaultMutableTreeNode(
                "VarDecl: " + node.getName() + tipoLabel + " (linha " + node.getLine() + ")"
        );
        addChild(declNode, node.getInitializer());
        return declNode;
    }

    @Override
    public DefaultMutableTreeNode visitAssign(AssignNode node) {
        DefaultMutableTreeNode assignNode = new DefaultMutableTreeNode(
                "Assign: " + node.getName() + " (linha " + node.getLine() + ")"
        );
        addChild(assignNode, node.getValue());
        return assignNode;
    }

    @Override
    public DefaultMutableTreeNode visitIf(IfNode node) {
        DefaultMutableTreeNode ifNode = new DefaultMutableTreeNode("If (linha " + node.getLine() + ")");

        if (node.getCondition() != null) {
            DefaultMutableTreeNode condBranch = new DefaultMutableTreeNode("Condition");
            addChild(condBranch, node.getCondition());
            ifNode.add(condBranch);
        }

        if (node.getThenBranch() != null) {
            DefaultMutableTreeNode thenBranch = new DefaultMutableTreeNode("Then");
            addChild(thenBranch, node.getThenBranch());
            ifNode.add(thenBranch);
        }

        if (node.getElseBranch() != null) {
            DefaultMutableTreeNode elseBranch = new DefaultMutableTreeNode("Else");
            addChild(elseBranch, node.getElseBranch());
            ifNode.add(elseBranch);
        }
        return ifNode;
    }

    @Override
    public DefaultMutableTreeNode visitWhile(WhileNode node) {
        DefaultMutableTreeNode whileNode = new DefaultMutableTreeNode("While (linha " + node.getLine() + ")");

        if (node.getCondition() != null) {
            DefaultMutableTreeNode condBranch = new DefaultMutableTreeNode("Condition");
            addChild(condBranch, node.getCondition());
            whileNode.add(condBranch);
        }

        if (node.getBody() != null) {
            DefaultMutableTreeNode bodyBranch = new DefaultMutableTreeNode("Body");
            addChild(bodyBranch, node.getBody());
            whileNode.add(bodyBranch);
        }

        return whileNode;
    }

    @Override
    public DefaultMutableTreeNode visitFunctionCall(FunctionCallNode node) {
        DefaultMutableTreeNode callNode = new DefaultMutableTreeNode(
                "Call: " + node.getFunctionName() + " (linha " + node.getLine() + ")"
        );
        for (AstNode arg : node.getArguments()) {
            addChild(callNode, arg);
        }
        return callNode;
    }

    @Override
    public DefaultMutableTreeNode visitPrint(PrintNode node) {
        DefaultMutableTreeNode printNode = new DefaultMutableTreeNode("Print (linha " + node.getLine() + ")");
        addChild(printNode, node.getExpression());
        return printNode;
    }

    @Override
    public DefaultMutableTreeNode visitUnary(UnaryNode node) {
        DefaultMutableTreeNode unaryNode = new DefaultMutableTreeNode("Unary (" + node.getOperator() + ")");
        addChild(unaryNode, node.getOperand());
        return unaryNode;
    }

    @Override
    public DefaultMutableTreeNode visitBinary(BinaryNode node) {
        DefaultMutableTreeNode binNode = new DefaultMutableTreeNode("Binary (" + node.getOperator() + ")");
        addChild(binNode, node.getLeft());
        addChild(binNode, node.getRight());
        return binNode;
    }

    @Override
    public DefaultMutableTreeNode visitLiteral(LiteralNode node) {
        return new DefaultMutableTreeNode("Literal [" + node.getType() + "]: " + node.getValue());
    }

    @Override
    public DefaultMutableTreeNode visitVariable(VariableNode node) {
        return new DefaultMutableTreeNode("Var: " + node.getName());
    }
}