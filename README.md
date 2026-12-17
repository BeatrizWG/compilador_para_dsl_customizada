# Compilador para DSL Customizada

Projeto desenvolvido em Java com Maven e ANTLR4 para análise léxica, análise sintática (com geração de AST), gerenciamento de tabela de símbolos e verificação de escopo de uma DSL customizada.

## Requisitos e Ambiente de Desenvolvimento

* **IDE:** IntelliJ IDEA (Community ou Ultimate).
* **JDK:** OpenJDK **21** (ou superior compatível com o `target 21` configurado no `pom.xml`).
* **Build:** Maven (já incluso via *Maven Wrapper* `./mvnw` no repositório).
* **Extensões recomendadas no IntelliJ IDEA:**
  * **ANTLR v4** (*ANTLR v4 grammar plugin*): destaque de sintaxe, navegação e visualização interativa da *Parse Tree* para arquivos `.g4`.
  * **Maven** (nativa do IntelliJ): gerenciamento de dependências e recarregamento do projeto (`Reload All Maven Projects`).

> **Dica (IntelliJ IDEA):** após rodar `./mvnw clean package` pela primeira vez ou alterar `programa.g4`, recarregue o projeto Maven para que a pasta `target/generated-sources/antlr4` seja indexada como *Generated Sources Root*.

## Como usar

Primeiro, gere o JAR do projeto com Maven:

```
./mvnw clean package

```

Para utilizar o compilador, execute o JAR da seguinte forma:

```
java -jar target/compiler.jar -i <FILE> -v

```

* **`-i` (obrigatório):** Caminho para o arquivo contendo o código-fonte da DSL (ex.: `tests/teste_valido.expr`).

* **`-v` (opcional):** Habilita o modo *verbose*, exibindo as janelas gráficas da **Abstract Syntax Tree (AST)** e da **ANTLR4 Parse Tree** após a validação semântica.

> **Dica (Windows PowerShell):** caso os acentos apareçam distorcidos no terminal, execute `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8` antes de rodar o JAR.

## Instruções e Comandos

Os seguintes comandos, funções e operadores são aceitos pela gramática `programa.g4`:

### Declaração e Atribuição

| Sintaxe | Descrição | Tipos de Token Usados | 
| ----- | ----- | ----- | 
| `tipo ID` | Declara uma variável sem valor inicial no escopo atual. | `TIPO_INT`, `TIPO_FLOAT`, `TIPO_STRING`, `ID` | 
| `tipo ID = expr` | Declara uma variável e a inicializa com o valor da expressão `expr`. | `TIPO_INT`, `TIPO_FLOAT`, `TIPO_STRING`, `ID`, `OP_ATRIBUICAO` | 
| `ID = expr` | Atribui o resultado de `expr` a uma variável já declarada. | `ID`, `OP_ATRIBUICAO` | 

### Entrada/Saída e Funções Embutidas

| Sintaxe | Descrição | Tipos de Token Usados | 
| ----- | ----- | ----- | 
| `print(expr)` | Exibe o valor da expressão `expr` na saída. | `PRINT`, `ABRE_PARENTESES`, `FECHA_PARENTESES` | 
| `calcular_media(expr1, expr2)` | Calcula a média entre duas expressões numéricas. | `CALCULAR_MEDIA`, `VIRGULA` | 
| `verificar_aprovacao(expr)` | Verifica a aprovação a partir do valor de `expr`. | `VERIFICAR_APROVACAO` | 

### Controle de Fluxo

| Sintaxe | Descrição | Tipos de Token Usados | 
| ----- | ----- | ----- | 
| `{ ... }` | Define um bloco de comandos com seu próprio escopo aninhado. | `ABRE_CHAVES`, `FECHA_CHAVES` | 
| `if (expr) bloco` | Executa `bloco` caso a condição `expr` seja verdadeira. | `IF`, `ABRE_PARENTESES`, `FECHA_PARENTESES` | 
| `if (expr) bloco1 else bloco2` | Executa `bloco1` se `expr` for verdadeira; caso contrário, executa `bloco2`. | `IF`, `ELSE` | 
| `while (expr) bloco` | Repete a execução de `bloco` enquanto `expr` for verdadeira. | `WHILE` | 

### Aritmética

| Operador | Descrição | Tipos de Token Usados | 
| ----- | ----- | ----- | 
| `+` | Soma duas expressões (`ESQ + DIR`). | `OP_SOMA` | 
| `-` | Subtrai duas expressões (`ESQ - DIR`). | `OP_SUBTRACAO` | 
| `*` | Multiplica duas expressões (`ESQ * DIR`). | `OP_MULTIPLICACAO` | 
| `/` | Divide duas expressões (`ESQ / DIR`). | `OP_DIVISAO` | 

### Relacionais

| Operador | Descrição | Tipos de Token Usados | 
| ----- | ----- | ----- | 
| `>` | Verifica se `ESQ > DIR`. | `OP_MAIOR` | 
| `<` | Verifica se `ESQ < DIR`. | `OP_MENOR` | 
| `>=` | Verifica se `ESQ >= DIR`. | `OP_MAIOR_IGUAL` | 
| `<=` | Verifica se `ESQ <= DIR`. | `OP_MENOR_IGUAL` | 
| `==` | Verifica se `ESQ == DIR`. | `OP_IGUAL` | 
| `!=` | Verifica se `ESQ != DIR`. | `OP_DIFERENTE` | 

### Lógicos

| Operador | Descrição | Tipos de Token Usados | 
| ----- | ----- | ----- | 
| `&&` | Operação lógica E (`ESQ && DIR`). | `OP_E_LOGICO` | 
| `\|\|`| Operação lógica OU (`ESQ && DIR`).| `OP_OU_LOGICO`|

### Precedência e Agrupamento

| Sintaxe | Descrição | Tipos de Token Usados | 
| ----- | ----- | ----- | 
| `(expr)` | Agrupa e altera a ordem de avaliação de uma expressão. | `ABRE_PARENTESES`, `FECHA_PARENTESES` | 

## Exemplo de Código

```
float nota1 = 8.5
float nota2 = 9.0
float media = calcular_media(nota1, nota2)
int aprovado
print(media)

```

## Observações

* **`INT`:** Representa números inteiros (`[0-9]+`).

* **`FLOAT`:** Representa números de ponto flutuante (`[0-9]+ '.' [0-9]+`).

* **`STRING`:** Representa cadeias de caracteres delimitadas por aspas duplas (`"..."`), sem quebra de linha interna.

* **`ID`:** Identificador para nomes de variáveis (`[a-zA-Z_][a-zA-Z_0-9]*`).

* **`TIPO_INT`, `TIPO_FLOAT`, `TIPO_STRING`:** Palavras reservadas de tipo (`int`, `float`, `string`).

* **`QUEBRA_LINHA`:** Quebra de linha (`\r` ou `\n`), utilizada para separar comandos.

* **`COMENTARIO_LINHA`:** Comentários de linha iniciados por `//` (ignorados pelo analisador léxico).

* **`ESPACO_BRANCO`:** Espaços e tabulações (ignorados pelo analisador léxico).

* **Escopos:** Cada bloco `{ ... }`, `if`, `else` e `while` cria um escopo próprio gerenciado pela `TabelaSimbolos`, impedindo uso de variáveis não declaradas ou redeclaração no mesmo escopo.