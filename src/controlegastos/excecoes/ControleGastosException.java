package controlegastos.excecoes;

/** Exceção-base para erros previstos nas operações do controle de gastos. */
public class ControleGastosException extends Exception {
    private static final long serialVersionUID = 1L;

    public ControleGastosException(String mensagem) {
        super(mensagem);
    }
}
