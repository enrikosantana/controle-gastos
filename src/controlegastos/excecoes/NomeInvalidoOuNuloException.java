package controlegastos.excecoes;

/** Nome ou descrição nulo, vazio ou só com espaços em branco. */
public class NomeInvalidoOuNuloException extends ControleGastosException {
    private static final long serialVersionUID = 1L;

    public NomeInvalidoOuNuloException() {
        super("O nome e a descrição não podem ser nulos, vazios ou conter apenas espaços.");
    }

    // Segundo construtor (sobrecarga): permite uma mensagem específica.
    public NomeInvalidoOuNuloException(String mensagem) {
        super(mensagem);
    }
}
