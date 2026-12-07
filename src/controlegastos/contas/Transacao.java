package controlegastos.contas;

import java.time.LocalDate;

import controlegastos.categorias.Categoria;
import controlegastos.util.Moeda;

/** Superclasse das movimentações financeiras (Receita e Despesa). */
public abstract class Transacao {
    // Estático: gerador de identificadores compartilhado por todas as transações.
    private static int proximoId = 1;

    // De instância: cada transação tem os seus dados.
    private final int identificador;
    private final String nome;
    private final String descricao;
    private final double valor;
    private final LocalDate data;
    private final Categoria categoria;

    // protected: só as subclasses constroem transações (via super).
    protected Transacao(String nome, String descricao, double valor, LocalDate data, Categoria categoria) {
        this(proximoId++, nome, descricao, valor, data, categoria);
    }

    protected Transacao(int identificador, String nome, String descricao, double valor,
                        LocalDate data, Categoria categoria) {
        this.identificador = identificador;
        if (identificador >= proximoId) proximoId = identificador + 1;
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        // Decisão: sem data informada, assume-se a data de hoje.
        this.data = data != null ? data : LocalDate.now();
        this.categoria = categoria;
    }

    public int getIdentificador() { return identificador; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }
    public LocalDate getData() { return data; }
    public Categoria getCategoria() { return categoria; }

    /** Efeito da transação no saldo: +valor (receita) ou -valor (despesa). */
    public abstract double getEfeitoNoSaldo();

    /** "RECEITA" ou "DESPESA". */
    public abstract String getTipo();

    @Override
    public String toString() {
        return getTipo() + " #" + identificador + " - " + nome + " (" + categoria + ") "
                + Moeda.formatar(valor);
    }
}
