package controlegastos.contas;

import java.time.LocalDate;

import controlegastos.categorias.Categoria;

/** Saída de dinheiro: subtrai o valor do saldo. */
public class Despesa extends Transacao {
    public Despesa(String nome, String descricao, double valor, LocalDate data, Categoria categoria) {
        super(nome, descricao, valor, data, categoria);
    }

    // Acesso de pacote: só a Conta usa, para recriar a transação com o mesmo ID na atualização.
    Despesa(int id, String nome, String descricao, double valor, LocalDate data, Categoria categoria) {
        super(id, nome, descricao, valor, data, categoria);
    }

    @Override
    public double getEfeitoNoSaldo() { return -getValor(); }

    @Override
    public String getTipo() { return "DESPESA"; }

    // Sobrescrita: especializa o toString() de Transacao (que já sobrescreve Object.toString()).
    @Override
    public String toString() { return super.toString(); }
}
