# Controle de Gastos

Trabalho prático de Orientação por Objetos (UnB/FGA, Prof. André Luiz Peron Martins Lanna).
Aplicação de console em Java que registra receitas e despesas de uma conta, classifica cada
uma em um plano de contas, mantém o saldo atualizado e imprime o extrato.

## Requisitos

- JDK 17 ou superior.
- Somente a biblioteca padrão do Java (sem frameworks, banco de dados ou bibliotecas externas).

## Conteúdo do projeto

```text
.
├── README.md
├── ROTEIRO_DE_TESTES.md
├── Relatorio_Controle_de_Gastos.pdf
├── UML_Controle_de_Gastos.pdf   (diagrama de classes completo; também em .png e .dot)
└── src/
    └── controlegastos/
        ├── Main.java
        ├── categorias/   Categoria, PlanoDeContas
        ├── contas/       Conta, Transacao (abstrata), Receita, Despesa, Imprimivel, Relatorio<T>
        ├── excecoes/     ControleGastosException e as exceções específicas
        └── util/         Moeda (formatação de valores)
```

## Como compilar e executar

Abra o terminal na pasta do projeto (a que contém `src/`).

### Linux ou macOS

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out controlegastos.Main
```

### Windows (PowerShell)

```powershell
chcp 65001
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out controlegastos.Main
```

O comando `chcp 65001` deixa o console em UTF-8; sem ele, acentos e o travessão do extrato podem
aparecer trocados por outros caracteres (isso não afeta o funcionamento). Se ainda assim
aparecerem símbolos estranhos, execute com
`java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out controlegastos.Main`.

## O que o programa demonstra

A classe `Main` executa o roteiro de demonstração do enunciado:

1. as cinco transações da seção 4.1 e o extrato;
2. a atualização e a remoção da seção 4.2, com o extrato final (saldo R$ 2.499,60);
3. as sete situações de exceção E1 a E7 (seção 4.3), cada uma capturada e exibida com a sua
   mensagem, conferindo que a conta permaneceu igual;
4. três casos extras: ordem de verificação (categoria antes do valor) e ID inexistente em
   remoção e atualização;
5. a conferência do saldo final com o valor esperado;
6. os extratos filtrados por categoria e por período e os relatórios genéricos
   (`Relatorio<Receita>` e `Relatorio<Despesa>`).

## Decisões de interpretação do enunciado

- Os pacotes foram adaptados em relação à sugestão do enunciado: `categorias`, `contas`,
  `excecoes` e `util`; a `Main` fica no pacote raiz `controlegastos`.
- Além das quatro exceções exigidas, existe `TransacaoNaoEncontradaException` (ID inexistente
  em atualização ou remoção), para que nenhuma operação encerre o programa com erro.
- Sem data informada, a transação assume a data de hoje.
- Valores em `double`, com tolerância de 0,000001 na comparação do saldo.

## Testes

O roteiro, com entradas, resultados esperados e resultados obtidos, está em
`ROTEIRO_DE_TESTES.md`. A explicação das decisões de projeto e o mapa de conceitos estão em
`Relatorio_Controle_de_Gastos.pdf`.
