package controlegastos.util;

import java.util.Locale;

/**
 * Utilitário estático de formatação de valores em reais.
 * Classe final com construtor privado: não é instanciada (só elementos estáticos).
 */
public final class Moeda {
    /** Localidade usada em toda a aplicação para formatar números (vírgula decimal). */
    public static final Locale BR = Locale.forLanguageTag("pt-BR");

    private Moeda() { }

    /** Formata um valor como "R$ 1.234,56". */
    public static String formatar(double valor) {
        return String.format(BR, "R$ %,.2f", valor);
    }
}
