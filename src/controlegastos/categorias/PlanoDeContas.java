package controlegastos.categorias;

import java.util.List;

import controlegastos.excecoes.CategoriaNaoDefinidaException;

/** Plano de contas: cria somente as categorias previstas no enunciado. */
public class PlanoDeContas {
    // Estáticas e imutáveis: dados compartilhados por todas as instâncias.
    private static final List<String> RECEITAS = List.of(
            "Salários", "Honorários", "Rendimentos", "Outras receitas");
    private static final List<String> DESPESAS = List.of(
            "Moradia", "Luz", "Água", "Comunicações", "Alimentação",
            "Transporte", "Saúde", "Educação", "Lazer", "Outras despesas");

    public Categoria criarReceita(String nome) throws CategoriaNaoDefinidaException {
        return criar(nome, Categoria.Tipo.RECEITA, RECEITAS);
    }

    public Categoria criarDespesa(String nome) throws CategoriaNaoDefinidaException {
        return criar(nome, Categoria.Tipo.DESPESA, DESPESAS);
    }

    // Sobrecarga: o tipo vem como texto ("Receita" ou "Despesa").
    public Categoria criar(String tipo, String nome) throws CategoriaNaoDefinidaException {
        if (tipo == null) throw new CategoriaNaoDefinidaException("Tipo da categoria não informado.");
        if ("Receita".equalsIgnoreCase(tipo.trim())) return criarReceita(nome);
        if ("Despesa".equalsIgnoreCase(tipo.trim())) return criarDespesa(nome);
        throw new CategoriaNaoDefinidaException("Tipo inválido: " + tipo);
    }

    private Categoria criar(String nome, Categoria.Tipo tipo, List<String> permitidas)
            throws CategoriaNaoDefinidaException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new CategoriaNaoDefinidaException("A categoria não foi informada.");
        }
        for (String item : permitidas) {
            if (item.equalsIgnoreCase(nome.trim())) return new Categoria(item, tipo);
        }
        throw new CategoriaNaoDefinidaException("Categoria não permitida: " + nome);
    }
}
