package controlegastos.contas;

import java.time.LocalDate;

import controlegastos.categorias.Categoria;

/** Entrada de dinheiro: soma o valor ao saldo. */
public class Receita extends Transacao {
    public Receita(String nome, String descricao, double valor, LocalDate data, Categoria categoria) {
        super(nome, descricao, valor, data, categoria);
    }

    // Acesso de pacote: só a Conta usa, para recriar a transação com o mesmo ID na atualização.
    Receita(int id, String nome, String descricao, double valor, LocalDate data, Categoria categoria) {
        super(id, nome, descricao, valor, data, categoria);
    }

    @Override
    public double getEfeitoNoSaldo() { return getValor(); }

    @Override
    public String getTipo() { return "RECEITA"; }

    // Sobrescrita: especializa o toString() de Transacao (que já sobrescreve Object.toString()).
    @Override
    public String toString() { return super.toString(); }
}
