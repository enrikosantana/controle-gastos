package controlegastos.excecoes;

import controlegastos.util.Moeda;

/** Operação que deixaria o saldo da conta negativo. */
public class SaldoInsuficienteException extends ControleGastosException {
    private static final long serialVersionUID = 1L;

    public SaldoInsuficienteException(double saldoDisponivel, double valor) {
        super("Saldo insuficiente: disponível " + Moeda.formatar(saldoDisponivel)
                + "; valor da operação " + Moeda.formatar(valor) + ".");
    }
}
