grammar programa;

programa: NEWLINE* (comando (NEWLINE+ comando)* NEWLINE*)? EOF;

comando: declaracao
    | atribuicao
    | condicional
    | repeticao
    | chamadaFuncao
    | imprimir
    | bloco
    ;

declaracao: VAR ID '=' expressao;

atribuicao: ID '=' expressao;

condicional: IF '(' expressao ')' NEWLINE* bloco (NEWLINE* ELSE NEWLINE* bloco)?;

repeticao: WHILE '(' expressao ')' NEWLINE* bloco;

chamadaFuncao: CALCULAR_MEDIA '(' expressao ',' expressao ')'
    | VERIFICAR_APROVACAO '(' expressao ')'
    ;

imprimir: PRINT '(' expressao ')';

bloco: '{' NEWLINE* (comando (NEWLINE+ comando)* NEWLINE*)? '}';

expressao: '(' expressao ')'                                                         # Parenthesized
    | OP=('-' | '!') expressao                                                       # Unary
    | LEFT=expressao OP=('*' | '/') RIGHT=expressao                                  # Multiplicative
    | LEFT=expressao OP=('+' | '-') RIGHT=expressao                                  # Additive
    | LEFT=expressao OP=('>' | '<' | '>=' | '<=' | '==' | '!=') RIGHT=expressao      # Relational
    | LEFT=expressao OP=('&&' | '||') RIGHT=expressao                                # Logical
    | chamadaFuncao                                                                  # FunctionCall
    | FLOAT                                                                          # FloatLiteral
    | INT                                                                            # IntLiteral
    | STRING                                                                         # StringLiteral
    | ID                                                                             # Variable
    ;

VAR                 : 'var';
IF                  : 'if';
ELSE                : 'else';
WHILE               : 'while';
CALCULAR_MEDIA      : 'calcular_media';
VERIFICAR_APROVACAO : 'verificar_aprovacao';
PRINT               : 'print';

FLOAT               : [0-9]+ '.' [0-9]+;
INT                 : [0-9]+;
STRING              : '"' (~["\r\n])* '"';
ID                  : [a-zA-Z_][a-zA-Z_0-9]*;

NEWLINE             : [\r\n]+;
LINE_COMMENT        : '//' ~[\r\n]* -> skip;
WS                  : [ \t]+ -> skip;