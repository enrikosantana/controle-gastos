package controlegastos.contas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import controlegastos.util.Moeda;

/**
 * Polimorfismo paramétrico: classe genérica própria do grupo.
 * O parâmetro de tipo é limitado a Transacao, então Relatorio&lt;Receita&gt; só aceita receitas
 * e Relatorio&lt;Despesa&gt; só aceita despesas.
 */
public class Relatorio<T extends Transacao> {
    private final String titulo;
    private final List<T> itens = new ArrayList<>();

    public Relatorio(String titulo) { this.titulo = titulo; }

    public void adicionar(T item) {
        if (item != null) itens.add(item);
    }

    public List<T> getItens() {
        return Collections.unmodifiableList(new ArrayList<>(itens));
    }

    /** Soma dos valores (sempre positivos) dos itens do relatório. */
    public double total() {
        double soma = 0;
        for (T item : itens) soma += item.getValor();
        return soma;
    }

    public void exibir() {
        System.out.println("\n--- " + titulo + " ---");
        for (T item : itens) System.out.println(item);
        System.out.println("Total: " + Moeda.formatar(total()));
    }
}
