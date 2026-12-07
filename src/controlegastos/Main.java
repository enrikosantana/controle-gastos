package controlegastos;

import java.time.LocalDate;

import controlegastos.categorias.Categoria;
import controlegastos.categorias.PlanoDeContas;
import controlegastos.contas.Conta;
import controlegastos.contas.Imprimivel;
import controlegastos.contas.Transacao;
import controlegastos.excecoes.ControleGastosException;
import controlegastos.util.Moeda;

/** Roteiro de demonstração: cria objetos e envia mensagens a eles (sem regras de negócio). */
public class Main {
    private static final double SALDO_ESPERADO = 2499.60;

    public static void main(String[] args) {
        PlanoDeContas plano = new PlanoDeContas();
        try {
            Conta conta = new Conta("Maria Souza");

            Categoria salarios = plano.criarReceita("Salários");
            Categoria honorarios = plano.criarReceita("Honorários");
            Categoria luz = plano.criarDespesa("Luz");
            Categoria alimentacao = plano.criarDespesa("Alimentação");
            Categoria comunicacoes = plano.criarDespesa("Comunicações");
            Categoria transporte = plano.criarDespesa("Transporte");

            System.out.println("=== CADASTRO DAS CINCO TRANSAÇÕES (4.1) ===");
            int idSalario = conta.inserir("Empresa Alfa Ltda.", "Pagamento mensal", 3500.00,
                    LocalDate.of(2026, 12, 1), salarios);
            int idEnergia = conta.inserir("Companhia de Energia", "Conta de luz", 180.50,
                    LocalDate.of(2026, 12, 2), luz);
            int idMercado = conta.inserir("Supermercado Bom Preço", "Compras do mês", 650.00,
                    LocalDate.of(2026, 12, 3), alimentacao);
            int idJoao = conta.inserir("João Silva (cliente)", "Serviço prestado", 800.00,
                    LocalDate.of(2026, 12, 4), honorarios);
            conta.inserir("Operadora Conecta", "Plano de telefone", 119.90,
                    LocalDate.of(2026, 12, 5), comunicacoes);
            conta.imprimirExtrato();

            System.out.println("\n=== ATUALIZAÇÃO E REMOÇÃO (4.2) ===");
            conta.atualizar(idMercado, "Supermercado Bom Preço", "Compras do mês (ajustado)",
                    700.00, LocalDate.of(2026, 12, 3), alimentacao);
            System.out.println("Saldo após atualizar a transação " + idMercado + ": "
                    + Moeda.formatar(conta.consultarSaldo()) + " (esperado: R$ 3.299,60)");
            conta.remover(idJoao);
            System.out.println("Saldo após remover a transação " + idJoao + ": "
                    + Moeda.formatar(conta.consultarSaldo()) + " (esperado: R$ 2.499,60)");
            conta.imprimirExtrato();

            System.out.println("\n=== SITUAÇÕES DE EXCEÇÃO (4.3: E1 A E7) ===");
            LocalDate dia6 = LocalDate.of(2026, 12, 6);
            executarCaso("E1 - despesa maior que o saldo", conta, () ->
                    conta.inserir("Concessionária Veloz", "Despesa acima do saldo", 5000.00, dia6, transporte));
            executarCaso("E2 - valor negativo", conta, () ->
                    conta.inserir("Padaria Pão Quente", "Compra inválida", -50.00, dia6, alimentacao));
            executarCaso("E3 - nome vazio", conta, () ->
                    conta.inserir("", "Compra", 20.00, dia6, alimentacao));
            executarCaso("E4 - categoria ausente", conta, () ->
                    conta.inserir("Farmácia Vida", "Medicamentos", 40.00, dia6, null));
            executarCaso("E5 - receita com categoria de despesa", conta, () ->
                    conta.inserirReceita("Empresa Beta", "Pagamento", 100.00, dia6, luz));
            executarCaso("E6 - remoção que deixaria saldo negativo", conta, () ->
                    conta.remover(idSalario));
            executarCaso("E7 - atualização que deixaria saldo negativo", conta, () ->
                    conta.atualizar(idEnergia, "Companhia de Energia", "Conta reajustada",
                            9000.00, LocalDate.of(2026, 12, 2), luz));

            System.out.println("\n=== CASOS EXTRAS (ordem de verificação e ID inexistente) ===");
            executarCaso("X1 - categoria incompatível E valor negativo (vale a categoria)", conta, () ->
                    conta.inserirReceita("Empresa Beta", "Pagamento", -10.00, dia6, luz));
            executarCaso("X2 - remover ID inexistente", conta, () -> conta.remover(999));
            executarCaso("X3 - atualizar ID inexistente", conta, () ->
                    conta.atualizar(999, "Empresa Beta", "Pagamento", 10.00, dia6, salarios));

            System.out.println("\n=== SALDO APÓS AS TENTATIVAS INVÁLIDAS ===");
            System.out.println("Saldo: " + Moeda.formatar(conta.consultarSaldo())
                    + " (esperado: R$ 2.499,60)");
            boolean correto = Math.abs(conta.consultarSaldo() - SALDO_ESPERADO) < 0.005;
            System.out.println("Conferência do saldo final: " + (correto ? "CORRETO" : "DIVERGENTE"));

            // Inclusão: referência do tipo da interface apontando para um objeto Conta.
            Imprimivel impressora = conta;
            impressora.imprimirExtrato();

            System.out.println("\n=== EXTRATOS FILTRADOS (bônus) ===");
            conta.imprimirExtrato(alimentacao);
            conta.imprimirExtrato(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3));

            System.out.println("\n=== RELATÓRIOS GENÉRICOS (Relatorio<T extends Transacao>) ===");
            conta.relatorioReceitas().exibir();
            conta.relatorioDespesas().exibir();

            // Coerção implícita: o int 100 é convertido para double na chamada.
            System.out.println("\nCoerção int -> double: Moeda.formatar(100) = " + Moeda.formatar(100));

        } catch (ControleGastosException e) {
            System.out.println("Não foi possível concluir a demonstração: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface Operacao {
        void executar() throws ControleGastosException;
    }

    /** Executa a operação; se lançar exceção, mostra a mensagem, confere a conta e segue. */
    private static void executarCaso(String nome, Conta conta, Operacao operacao) {
        String estadoAntes = fotografarConta(conta);
        try {
            operacao.executar();
            System.out.println(nome + ": ATENÇÃO - a operação foi aceita.");
        } catch (ControleGastosException e) {
            boolean preservouEstado = fotografarConta(conta).equals(estadoAntes);
            System.out.println(nome + ": " + e.getClass().getSimpleName() + " - " + e.getMessage());
            System.out.println("Conta permaneceu igual: " + (preservouEstado ? "SIM" : "NÃO"));
        }
    }

    /** Texto com o saldo e todos os campos das transações, para comparar antes e depois. */
    private static String fotografarConta(Conta conta) {
        StringBuilder estado = new StringBuilder();
        estado.append(conta.consultarSaldo()).append('|');
        for (Transacao t : conta.getTransacoes()) {
            estado.append(t.getIdentificador()).append('|')
                    .append(t.getTipo()).append('|')
                    .append(t.getNome()).append('|')
                    .append(t.getDescricao()).append('|')
                    .append(t.getValor()).append('|')
                    .append(t.getData()).append('|')
                    .append(t.getCategoria().getNome()).append(';');
        }
        return estado.toString();
    }
}
