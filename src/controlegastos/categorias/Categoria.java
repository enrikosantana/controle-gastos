package controlegastos.categorias;

/**
 * Item do plano de contas. Imutável, e o construtor tem acesso de pacote:
 * só {@link PlanoDeContas} cria categorias, então toda Categoria existente é válida.
 */
public class Categoria {
    public enum Tipo { RECEITA, DESPESA }

    private final String nome;
    private final Tipo tipo;

    Categoria(String nome, Tipo tipo) {
        this.nome = nome;
        this.tipo = tipo;
    }

    public String getNome() { return nome; }
    public Tipo getTipo() { return tipo; }

    @Override
    public String toString() { return nome; }
}
