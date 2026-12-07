package controlegastos.excecoes;

/** Transação sem categoria, ou com categoria de tipo incompatível. */
public class CategoriaNaoDefinidaException extends ControleGastosException {
    private static final long serialVersionUID = 1L;

    public CategoriaNaoDefinidaException(String mensagem) {
        super(mensagem);
    }
}
