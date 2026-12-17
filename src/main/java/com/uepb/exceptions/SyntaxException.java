package com.uepb.exceptions;

public class SyntaxException extends RuntimeException {

    public SyntaxException(String message, int line, int column) {
        super("Erro sintático [%d:%d]: %s".formatted(
                line,
                column + 1,
                message
        ));
    }
}