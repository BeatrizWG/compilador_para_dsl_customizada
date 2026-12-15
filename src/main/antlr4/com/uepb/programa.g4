grammar programa;

programa
    : QUEBRA_LINHA* (comando (QUEBRA_LINHA+ comando)* QUEBRA_LINHA*)? EOF                                                # ProgramaPrincipal
    ;

comando
    : declaracao                                                                                                         # CmdDeclaracao
    | atribuicao                                                                                                         # CmdAtribuicao
    | condicional                                                                                                        # CmdCondicional
    | repeticao                                                                                                          # CmdRepeticao
    | chamadaFuncao                                                                                                      # CmdChamadaFuncao
    | imprimir                                                                                                           # CmdImprimir
    | bloco                                                                                                              # CmdBloco
    ;

declaracao
    : tipo ID (OP_ATRIBUICAO expressao)?                                                                      # DeclaracaoVariavel
    ;

atribuicao
    : ID OP_ATRIBUICAO expressao                                                                              # AtribuicaoVariavel
    ;

condicional
    : IF ABRE_PARENTESES expressao FECHA_PARENTESES QUEBRA_LINHA* bloco
      (QUEBRA_LINHA* ELSE QUEBRA_LINHA* bloco)?                                                                          # EstruturaSe
    ;

repeticao
    : WHILE ABRE_PARENTESES expressao FECHA_PARENTESES QUEBRA_LINHA* bloco                                               # EstruturaEnquanto
    ;

chamadaFuncao
    : CALCULAR_MEDIA ABRE_PARENTESES expressao VIRGULA expressao FECHA_PARENTESES                                        # ChamadaCalcularMedia
    | VERIFICAR_APROVACAO ABRE_PARENTESES expressao FECHA_PARENTESES                                                     # ChamadaVerificarAprovacao
    ;

imprimir
    : PRINT ABRE_PARENTESES expressao FECHA_PARENTESES                                                                   # ComandoImprimir
    ;

bloco
    : ABRE_CHAVES QUEBRA_LINHA* (comando (QUEBRA_LINHA+ comando)* QUEBRA_LINHA*)? FECHA_CHAVES                           # BlocoComandos
    ;

expressao
    : ABRE_PARENTESES expressao FECHA_PARENTESES                                                                         # ExpressaoParenteses
    | ESQ=expressao OP=(OP_MULTIPLICACAO | OP_DIVISAO) DIR=expressao                                                     # Multiplicativa
    | ESQ=expressao OP=(OP_SOMA | OP_SUBTRACAO) DIR=expressao                                                            # Aditiva
    | ESQ=expressao OP=(OP_MAIOR | OP_MENOR | OP_MAIOR_IGUAL | OP_MENOR_IGUAL | OP_IGUAL | OP_DIFERENTE) DIR=expressao   # Relacional
    | ESQ=expressao OP=OP_E_LOGICO DIR=expressao                                                                         # LogicoE
    | ESQ=expressao OP=OP_OU_LOGICO DIR=expressao                                                                        # LogicoOu
    | chamadaFuncao                                                                                                      # ChamadaFuncaoExpr
    | FLOAT                                                                                                              # LiteralFloat
    | INT                                                                                                                # LiteralInt
    | STRING                                                                                                             # LiteralString
    | ID                                                                                                                 # Variavel
    ;

tipo
    : TIPO_INT                                                                                                           # TipoInteiro
    | TIPO_FLOAT                                                                                                         # TipoFlutuante
    | TIPO_STRING                                                                                                        # TipoTexto
    ;

TIPO_INT                : 'int';
TIPO_FLOAT              : 'float';
TIPO_STRING             : 'string';

IF                      : 'if';
ELSE                    : 'else';
WHILE                   : 'while';
CALCULAR_MEDIA          : 'calcular_media';
VERIFICAR_APROVACAO     : 'verificar_aprovacao';
PRINT                   : 'print';

ABRE_PARENTESES         : '(';
FECHA_PARENTESES        : ')';
ABRE_CHAVES             : '{';
FECHA_CHAVES            : '}';
VIRGULA                 : ',';
OP_ATRIBUICAO           : '=';

OP_SOMA                 : '+';
OP_SUBTRACAO            : '-';
OP_MULTIPLICACAO        : '*';
OP_DIVISAO              : '/';

OP_MAIOR_IGUAL          : '>=';
OP_MENOR_IGUAL          : '<=';
OP_IGUAL                : '==';
OP_DIFERENTE            : '!=';
OP_MAIOR                : '>';
OP_MENOR                : '<';

OP_E_LOGICO             : '&&';
OP_OU_LOGICO            : '||';

FLOAT           : [0-9]+ '.' [0-9]+;
INT             : [0-9]+;
STRING          : '"' (~["\r\n])* '"';
ID              : [a-zA-Z_][a-zA-Z_0-9]*;

QUEBRA_LINHA            : [\r\n]+;
COMENTARIO_LINHA        : '//' ~[\r\n]* -> skip;
ESPACO_BRANCO           : [ \t]+ -> skip;