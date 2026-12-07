# Roteiro de testes – Controle de Gastos

Os casos abaixo reproduzem as seções 4.1, 4.2 e 4.3 do enunciado (T1 a T7 e E1 a E7) e mais três
casos extras (X1 a X3). Todos são executados pela `Main`; o "resultado obtido" é a saída real do
programa. Compilação e execução: ver `README.md`.

Código compilado com `-source 17 -target 17` (compatível com a JDK 17) e executado na JDK 21.

## Parte 1 – Transações válidas (seções 4.1 e 4.2)

| Caso | Entrada / operação | Resultado esperado | Resultado obtido |
|---|---|---|---|
| T1 | Inserir receita "Empresa Alfa Ltda." de R$ 3.500,00 (Salários) | Saldo R$ 3.500,00 | Saldo acumulado: R$ 3.500,00 |
| T2 | Inserir despesa "Companhia de Energia" de R$ 180,50 (Luz) | Saldo R$ 3.319,50 | Saldo acumulado: R$ 3.319,50 |
| T3 | Inserir despesa "Supermercado Bom Preço" de R$ 650,00 (Alimentação) | Saldo R$ 2.669,50 | Saldo acumulado: R$ 2.669,50 |
| T4 | Inserir receita "João Silva (cliente)" de R$ 800,00 (Honorários) | Saldo R$ 3.469,50 | Saldo acumulado: R$ 3.469,50 |
| T5 | Inserir despesa "Operadora Conecta" de R$ 119,90 (Comunicações) | Saldo R$ 3.349,60 | Saldo acumulado: R$ 3.349,60; SALDO FINAL: R$ 3.349,60 |
| T6 | Atualizar a transação 3 de R$ 650,00 para R$ 700,00 | Saldo R$ 3.299,60 | `Saldo após atualizar a transação 3: R$ 3.299,60` |
| T7 | Remover a transação 4 (receita de R$ 800,00) | Saldo R$ 2.499,60; o ID 4 não é reaproveitado | `Saldo após remover a transação 4: R$ 2.499,60`; extrato com IDs 1, 2, 3 e 5 (o 4 não reaparece) e SALDO FINAL: R$ 2.499,60 |

## Parte 2 – Situações de exceção (seção 4.3)

Em todos os casos a `Main` compara o estado da conta (saldo e todos os campos das transações)
antes e depois da tentativa e imprime "Conta permaneceu igual: SIM".

| Caso | Entrada / operação | Resultado esperado | Resultado obtido |
|---|---|---|---|
| E1 | Inserir despesa de R$ 5.000,00 (Concessionária Veloz, Transporte) | `SaldoInsuficienteException` | `SaldoInsuficienteException` – Saldo insuficiente: disponível R$ 2.499,60; valor da operação R$ 5.000,00. |
| E2 | Inserir despesa de R$ −50,00 (Padaria Pão Quente, Alimentação) | `ValorInvalidoException` | `ValorInvalidoException` – Valor inválido: R$ -50,00. Informe um valor maior que zero. |
| E3 | Inserir despesa com nome `""` e descrição "Compra" | `NomeInvalidoOuNuloException` | `NomeInvalidoOuNuloException` – O nome e a descrição não podem ser nulos, vazios ou conter apenas espaços. |
| E4 | Inserir despesa "Farmácia Vida" de R$ 40,00 sem categoria | `CategoriaNaoDefinidaException` | `CategoriaNaoDefinidaException` – A transação não tem categoria definida. |
| E5 | Inserir receita com categoria "Luz" (de despesa) | `CategoriaNaoDefinidaException` | `CategoriaNaoDefinidaException` – A categoria Luz é de DESPESA e não pode ser usada em uma transação de RECEITA. |
| E6 | Remover a transação 1 (receita de R$ 3.500,00) | `SaldoInsuficienteException`; transação 1 mantida | `SaldoInsuficienteException` – disponível R$ 2.499,60; valor da operação R$ 3.500,00. |
| E7 | Atualizar a transação 2 (despesa de R$ 180,50) para R$ 9.000,00 | `SaldoInsuficienteException`; transação 2 mantém R$ 180,50 | `SaldoInsuficienteException` – disponível R$ 2.680,10; valor da operação R$ 9.000,00. |

Em E7 o "disponível" já desconta o efeito da transação antiga: 2.499,60 + 180,50 = 2.680,10.

## Parte 3 – Casos extras

| Caso | Entrada / operação | Resultado esperado | Resultado obtido |
|---|---|---|---|
| X1 | Inserir receita de R$ −10,00 com categoria "Luz" (categoria incompatível **e** valor inválido) | `CategoriaNaoDefinidaException` (a categoria é verificada antes do valor) | `CategoriaNaoDefinidaException` – A categoria Luz é de DESPESA e não pode ser usada em uma transação de RECEITA. |
| X2 | Remover a transação de ID 999 | `TransacaoNaoEncontradaException`; programa continua | `TransacaoNaoEncontradaException` – Não existe transação com o ID 999. |
| X3 | Atualizar a transação de ID 999 | `TransacaoNaoEncontradaException`; programa continua | `TransacaoNaoEncontradaException` – Não existe transação com o ID 999. |

## Parte 4 – Conferências finais

| Verificação | Resultado esperado | Resultado obtido |
|---|---|---|
| Saldo após as dez tentativas inválidas | R$ 2.499,60 | `Saldo: R$ 2.499,60 (esperado: R$ 2.499,60)` e `Conferência do saldo final: CORRETO` |
| Extrato por categoria Alimentação | somente a transação 3 | ID 3 (R$ 700,00); SALDO FINAL: R$ 2.499,60 |
| Extrato do período 2026-12-01 a 2026-12-03 (datas impressas no formato ISO) | transações 1, 2 e 3 | IDs 1, 2 e 3; SALDO FINAL: R$ 2.499,60 |
| `Relatorio<Receita>` | 1 receita, total R$ 3.500,00 | Total: R$ 3.500,00 |
| `Relatorio<Despesa>` | 3 despesas, total R$ 1.000,40 | Total: R$ 1.000,40 |
| Coerção int para double | `Moeda.formatar(100)` | R$ 100,00 |
