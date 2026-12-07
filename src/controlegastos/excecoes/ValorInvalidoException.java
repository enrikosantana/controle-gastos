package controlegastos.excecoes;

import controlegastos.util.Moeda;

/** Valor negativo ou zero. */
public class ValorInvalidoException extends ControleGastosException {
    private static final long serialVersionUID = 1L;

    public ValorInvalidoException(double valor) {
        super("Valor inválido: " + Moeda.formatar(valor) + ". Informe um valor maior que zero.");
    }
}
