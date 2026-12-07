package controlegastos.excecoes;

/** Não existe transação com o identificador informado (atualização ou remoção). */
public class TransacaoNaoEncontradaException extends ControleGastosException {
    private static final long serialVersionUID = 1L;

    public TransacaoNaoEncontradaException(int identificador) {
        super("Não existe transação com o ID " + identificador + ".");
    }
}
