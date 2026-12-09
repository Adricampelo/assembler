# Assembler — Montador Hack

Montador (assembler) que traduz programas em Assembly Hack (`.asm`) para código de máquina binário (`.hack`), executável no CPU Emulator do Nand2Tetris.

O desenvolvimento seguiu duas etapas:

- **Etapa 1:** montador para programas sem símbolos (só números).
- **Etapa 2:** montador completo, com símbolos (rótulos, variáveis e símbolos pré-definidos), em duas passagens.

## Integrantes

| Nome completo                 | Matrícula   |
| ----------------------------- | ----------- |
| Adrielle Campelo Cunha Cajado | 20250013499 |
| Gabriela Florencio da Silva   | 20240065491 |

## Linguagem

**Java 17** (Maven e JUnit 5.10).

_Justificativa (opcional):_ _preencher_

## Estrutura do projeto

```
assembler/
├── pom.xml
├── src/
│   ├── main/java/
│   │   ├── Main.java                     # linha de comando e orquestração das duas passagens
│   │   ├── Assembler.java                # tradução das instruções e primeira passagem
│   │   ├── parser/Parser.java            # leitura, filtragem e decomposição das instruções
│   │   ├── code/Code.java                # tabelas comp, dest e jump
│   │   └── symboltable/SymbolTable.java  # símbolos pré-definidos, rótulos e variáveis
│   └── test/
│       ├── java/                         # testes unitários e de integração
│       └── resources/programs/           # programas .asm usados nos testes
└── projects/06/                          # programas oficiais do professor (Add, Max, Rect, Pong)
```

## Build e execução

Requisitos: **JDK 17 ou superior** e **Maven 3**.

```bash
mvn compile      # compila o projeto
mvn test         # executa os testes
```

Para montar um programa:

```bash
java -cp target/classes Main caminho/Prog.asm
```

O arquivo `caminho/Prog.hack` é gerado na mesma pasta do `.asm`.

No Windows (PowerShell):

```powershell
java -cp target/classes Main caminho\Prog.asm
```

## Como funciona

### Formato de saída

O `.hack` tem uma instrução por linha, cada uma com exatamente 16 caracteres `0`/`1`. Linhas em branco, comentários (`//`) e declarações de rótulo não geram linhas no arquivo.

### Módulos

| Módulo        | Responsabilidade                                                                                                               |
| ------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| `Parser`      | Lê o `.asm`, remove comentários e espaços, e decompõe cada instrução (`instructionType`, `symbol`, `dest`, `comp`, `jump`).    |
| `Code`        | Traduz os mnemônicos `dest`, `comp` e `jump` para bits. Aceita `DM` e `ADM` como sinônimos de `MD` e `AMD`.                    |
| `SymbolTable` | Guarda os símbolos pré-definidos (`R0`–`R15`, `SP`, `LCL`, `ARG`, `THIS`, `THAT`, `SCREEN`, `KBD`), os rótulos e as variáveis. |
| `Assembler`   | Traduz A-instructions e C-instructions e implementa a primeira passagem.                                                       |
| `Main`        | Lê o arquivo, executa as duas passagens e grava o `.hack`.                                                                     |

### Instruções

- **A-instruction** (`@valor`): vira `0` seguido do valor em 15 bits.
- **C-instruction** (`dest=comp;jump`): vira `111` + `comp` (7 bits) + `dest` (3 bits) + `jump` (3 bits).

### Duas passagens (Etapa 2)

1. **Primeira passagem:** percorre o programa contando apenas as instruções A e C. Ao encontrar `(XXX)`, registra `XXX` com o número da próxima instrução. Nenhum código é gerado. Isso permite usar um rótulo **antes** de ele ser declarado.
2. **Segunda passagem:** gera o código. Para cada `@xxx`:
   - se `xxx` é um número, usa o número;
   - se `xxx` já está na tabela (pré-definido ou rótulo), usa o endereço da tabela;
   - caso contrário, `xxx` é uma variável nova e recebe o próximo endereço livre, a partir de **16**.

## Exemplos de uso

```bash
java -cp target/classes Main projects/06/add/Add.asm     # gera projects/06/add/Add.hack
java -cp target/classes Main projects/06/max/Max.asm     # gera projects/06/max/Max.hack
java -cp target/classes Main projects/06/rect/Rect.asm   # gera projects/06/rect/Rect.hack
java -cp target/classes Main projects/06/pong/Pong.asm   # gera projects/06/pong/Pong.hack
```

Exemplo de tradução (`Add.asm` → `Add.hack`):

| Assembly | Binário            |
| -------- | ------------------ |
| `@2`     | `0000000000000010` |
| `D=A`    | `1110110000010000` |
| `@3`     | `0000000000000011` |
| `D=D+A`  | `1110000010010000` |
| `@0`     | `0000000000000000` |
| `M=D`    | `1110001100001000` |

## Testes

O projeto tem **35 testes** automatizados (`mvn test`): unitários de `Parser`, `Code`, `SymbolTable` e `Assembler`, mais testes de integração que montam programas completos.

### Resultado de cada programa

| Programa | Etapa           | Verificação                           | Resultado |
| -------- | --------------- | ------------------------------------- | --------- |
| `Add`    | 1               | `.hack` igual ao binário esperado     | ✅        |
| `MaxL`   | 1               | `.hack` igual ao binário esperado     | ✅        |
| `RectL`  | 1               | `.hack` igual ao binário esperado     | ✅        |
| `PongL`  | 1 (recomendado) | montagem sem erros, 16 bits por linha | ✅        |
| `Max`    | 2               | `.hack` idêntico ao de `MaxL`         | ✅        |
| `Rect`   | 2               | `.hack` idêntico ao de `RectL`        | ✅        |
| `Pong`   | 2 (recomendado) | `.hack` idêntico ao de `PongL`        | ✅        |

Os testes com os arquivos oficiais do professor ficam em `src/test/java/ProgramasOficiaisTest.java` e leem os programas de `projects/06/`.

### Comparação com o Assembler oficial

Além dos testes automatizados, os `.hack` gerados foram comparados com a referência do Assembler oficial do Nand2Tetris:

| Programa | Comparação com o Assembler oficial               | CPU Emulator                                                                          |
| -------- | ------------------------------------------------ | ------------------------------------------------------------------------------------- |
| `Add`    | binário esperado conferido no teste automatizado | ✅ `RAM[0] = 5`                                                                       |
| `Max`    | ✅ idêntico                                      | ✅ `RAM[2]` com o maior valor entre `RAM[0]` e `RAM[1]`                               |
| `Rect`   | ✅ idêntico                                      | ✅ retângulo de 16 pixels de largura e `RAM[0]` de altura, no canto superior esquerdo |
| `Pong`   | ✅ idêntico                                      | ✅ jogo executa e responde às setas                                                   |

Para repetir a comparação: gere o `.hack` oficial, salve como `Prog_referencia.hack` dentro de `projects/06/` e rode `mvn test`. Os testes `...IgualAReferenciaOficial` passam a ser executados.

## Histórico de commits

O histórico segue commits atômicos, com mensagens descritivas. A tag `etapa1` marca a conclusão da Etapa 1.

| Etapa | Commits                                                                                     |
| ----- | ------------------------------------------------------------------------------------------- |
| 1     | estrutura inicial, `Parser`, tabelas do `Code`, tradução de A e C, linha de comando, testes |
| 2     | `SymbolTable`, primeira passagem, resolução de símbolos e variáveis, testes dos programas   |

## Vídeo de Apresentação

https://youtu.be/LDeTrjzBkII
