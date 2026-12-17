
package com.uepb.interpreter;

import com.uepb.ast.*;
import com.uepb.exceptions.ExecutionException;

import java.util.*;

public class Interpreter implements AstVisitor<Object> {

    private final Deque<Map<String, Object>> escopos = new ArrayDeque<>();

    public Interpreter() {
        escopos.push(new HashMap<>());
    }

    public void executar(ProgramNode programa) {
        programa.accept(this);
    }

    private Object buscarVariavel(String nome, AstNode node) {
        for (Map<String, Object> escopo : escopos) {
            if (escopo.containsKey(nome)) {
                Object valor = escopo.get(nome);

                if (valor == null) {
                    throw erro(node, "Variavel '" + nome + "' nao inicializada.");
                }

                return valor;
            }
        }

        throw erro(node, "Variavel '" + nome + "' nao declarada.");
    }

    private ExecutionException erro(AstNode node, String mensagem) {
        return new ExecutionException(node.getLine(), mensagem);
    }

    @Override
    public Object visitProgram(ProgramNode node) {
        for (AstNode comando : node.getStatements()) {
            comando.accept(this);
        }
        return null;
    }

    @Override
    public Object visitBlock(BlockNode node) {
        escopos.push(new HashMap<>());

        try {
            for (AstNode comando : node.getStatements()) {
                comando.accept(this);
            }
        } finally {
            escopos.pop();
        }

        return null;
    }

    @Override
    public Object visitVarDecl(VarDeclNode node) {
        String nome = node.getName();

        if (escopos.peek().containsKey(nome)) {
            throw erro(node, "Variavel '" + nome + "' ja declarada.");
        }

        Object valor = null;

        if (node.getInitializer() != null) {
            valor = node.getInitializer().accept(this);
        }

        escopos.peek().put(nome, valor);

        return null;
    }

    @Override
    public Object visitAssign(AssignNode node) {
        String nome = node.getName();

        for (Map<String, Object> escopo : escopos) {
            if (escopo.containsKey(nome)) {
                Object valor = node.getValue().accept(this);
                escopo.put(nome, valor);
                return null;
            }
        }

        throw erro(node, "Variavel '" + nome + "' nao declarada.");
    }

    @Override
    public Object visitIf(IfNode node) {
        Object resultado = node.getCondition().accept(this);

        if (!(resultado instanceof Boolean)) {
            throw erro(node, "A condicao do if deve ser booleana.");
        }

        if ((Boolean) resultado) {
            node.getThenBranch().accept(this);
        } else if (node.getElseBranch() != null) {
            node.getElseBranch().accept(this);
        }

        return null;
    }

    @Override
    public Object visitWhile(WhileNode node) {
        while (true) {
            Object resultado = node.getCondition().accept(this);

            if (!(resultado instanceof Boolean)) {
                throw erro(node, "A condicao do while deve ser booleana.");
            }

            if (!(Boolean) resultado) {
                break;
            }

            node.getBody().accept(this);
        }

        return null;
    }

    @Override
    public Object visitFunctionCall(FunctionCallNode node) {

        List<Object> argumentos = new ArrayList<>();

        for (AstNode argumento : node.getArguments()) {
            argumentos.add(argumento.accept(this));
        }

        switch (node.getFunctionName()) {

            case "calcular_media":

                if (argumentos.size() != 2) {
                    throw erro(node,
                            "calcular_media exige exatamente duas notas.");
                }

                double nota1 = numero(argumentos.get(0), node);
                double nota2 = numero(argumentos.get(1), node);

                return (nota1 + nota2) / 2.0;

            case "verificar_aprovacao":

                if (argumentos.size() != 1) {
                    throw erro(node,
                            "verificar_aprovacao exige uma media.");
                }

                double media = numero(argumentos.get(0), node);

                if (media < 0 || media > 10) {
                    throw erro(node,
                            "A media deve estar entre 0 e 10.");
                }

                return media >= 7.0 ? "Aprovado" : "Reprovado";

            default:
                throw erro(node,
                        "Funcao desconhecida: " + node.getFunctionName());
        }
    }

    private double numero(Object valor, AstNode node) {
        if (!(valor instanceof Number)) {
            throw erro(node, "Era esperado um valor numerico.");
        }

        return ((Number) valor).doubleValue();
    }

    @Override
    public Object visitPrint(PrintNode node) {
        Object resultado = node.getExpression().accept(this);

        System.out.println(resultado);

        return null;
    }

    @Override
    public Object visitUnary(UnaryNode node) {
        Object valor = node.getOperand().accept(this);

        switch (node.getOperator()) {
            case "-":
                return -numero(valor, node);

            case "+":
                return numero(valor, node);

            case "!":
                if (valor instanceof Boolean) {
                    return !(Boolean) valor;
                }
                break;
        }

        throw erro(node, "Operador unario invalido.");
    }

    @Override
    public Object visitBinary(BinaryNode node) {
        String op = node.getOperator();

        Object esquerda = node.getLeft().accept(this);

        if (op.equals("&&")) {
            if (!(esquerda instanceof Boolean)) {
                throw erro(node, "Operacao logica exige valores booleanos.");
            }

            if (!(Boolean) esquerda) {
                return false;
            }
        }

        if (op.equals("||")) {
            if (!(esquerda instanceof Boolean)) {
                throw erro(node, "Operacao logica exige valores booleanos.");
            }

            if ((Boolean) esquerda) {
                return true;
            }
        }

        Object direita = node.getRight().accept(this);

        if (op.equals("+") &&
                esquerda instanceof String &&
                direita instanceof String) {
            return (String) esquerda + (String) direita;
        }

        if (op.equals("&&") || op.equals("||")) {
            if (!(direita instanceof Boolean)) {
                throw erro(node, "Operacao logica exige valores booleanos.");
            }

            return op.equals("&&")
                    ? (Boolean) esquerda && (Boolean) direita
                    : (Boolean) esquerda || (Boolean) direita;
        }

        if (op.equals("==") || op.equals("!=")) {
            boolean iguais;

            if (esquerda instanceof Number && direita instanceof Number) {
                iguais = Double.compare(
                        numero(esquerda, node),
                        numero(direita, node)
                ) == 0;
            } else {
                iguais = Objects.equals(esquerda, direita);
            }

            return op.equals("==") ? iguais : !iguais;
        }

        if (esquerda instanceof Number && direita instanceof Number) {

            double a = numero(esquerda, node);
            double b = numero(direita, node);

            boolean ambosInteiros =
                    esquerda instanceof Integer &&
                            direita instanceof Integer;

            switch (op) {
                case "+":
                    return ambosInteiros
                            ? ((Integer) esquerda) + ((Integer) direita)
                            : a + b;

                case "-":
                    return ambosInteiros
                            ? ((Integer) esquerda) - ((Integer) direita)
                            : a - b;

                case "*":
                    return ambosInteiros
                            ? ((Integer) esquerda) * ((Integer) direita)
                            : a * b;

                case "/":
                    if (b == 0) {
                        throw erro(node, "Divisao por zero.");
                    }

                    return ambosInteiros
                            ? ((Integer) esquerda) / ((Integer) direita)
                            : a / b;

                case ">":
                    return a > b;

                case "<":
                    return a < b;

                case ">=":
                    return a >= b;

                case "<=":
                    return a <= b;
            }
        }

        throw erro(node, "Operacao invalida: " + op);
    }

    @Override
    public Object visitVariable(VariableNode node) {
        return buscarVariavel(node.getName(), node);
    }

    @Override
    public Object visitLiteral(LiteralNode node) {
        return node.getValue();
    }
}