
package com.uepb.exceptions;

public class LexerException extends RuntimeException {
	
	private final int line;
    private final int column;

    public LexerException(String message, int line, int column) {
        super(message + " Linha: " + line + ", coluna: " + column);
        this.line = line;
        this.column = column;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }
}