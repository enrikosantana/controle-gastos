package controlegastos.contas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import controlegastos.categorias.Categoria;
import controlegastos.excecoes.CategoriaNaoDefinidaException;
import controlegastos.excecoes.ControleGastosException;
import controlegastos.excecoes.NomeInvalidoOuNuloException;
import controlegastos.excecoes.SaldoInsuficienteException;
import controlegastos.excecoes.TransacaoNaoEncontradaException;
import controlegastos.excecoes.ValorInvalidoException;
import controlegastos.util.Moeda;

/**
 * Conta de um titular: guarda as transações e mantém o saldo.
 * Toda operação valida primeiro e só depois altera a lista e o saldo; por isso, quando uma
 * exceção é lançada, a conta continua exatamente como estava.
 * Ordem de verificação (enunciado): 1) nome e descrição, 2) categoria, 3) valor, 4) saldo.
 */
public class Conta implements Imprimivel {
    // Estático: margem para erros de arredondamento de double na comparação do saldo.
    private static final double TOLERANCIA = 0.000001;

    private final String titular;
    private final List<Transacao> transacoes = new ArrayList<>();
    private double saldo;

    public Conta(String titular) {
        this.titular = titular;
        // Coerção implícita: o literal inteiro 0 é convertido para double.
        this.saldo = 0;
    }

    public String getTitular() { return titular; }
    public double consultarSaldo() { return saldo; }

    public List<Transacao> getTransacoes() {
        return Collections.unmodifiableList(new ArrayList<>(transacoes));
    }

    // ------------------------------------------------------------------ inserir

    // O tipo da transação (Receita/Despesa) vem do tipo da categoria.
    public int inserir(String nome, String descricao, double valor, LocalDate data, Categoria categoria)
            throws ControleGastosException {
        Categoria.Tipo tipo = categoria == null ? null : categoria.getTipo();
        return inserirPorTipo(nome, descricao, valor, data, categoria, tipo);
    }

    // Variante em que o chamador exige que a transação seja uma receita.
    public int inserirReceita(String nome, String descricao, double valor, LocalDate data, Categoria categoria)
            throws ControleGastosException {
        return inserirPorTipo(nome, descricao, valor, data, categoria, Categoria.Tipo.RECEITA);
    }

    // Variante em que o chamador exige que a transação seja uma despesa.
    public int inserirDespesa(String nome, String descricao, double valor, LocalDate data, Categoria categoria)
            throws ControleGastosException {
        return inserirPorTipo(nome, descricao, valor, data, categoria, Categoria.Tipo.DESPESA);
    }

    private int inserirPorTipo(String nome, String descricao, double valor, LocalDate data,
                               Categoria categoria, Categoria.Tipo tipo) throws ControleGastosException {
        validar(nome, descricao, categoria, valor, tipo);
        double novoSaldo = saldo + efeito(tipo, valor);
        // O saldo é verificado ANTES de criar o objeto, para que uma recusa não consuma um ID.
        verificarSaldo(novoSaldo, saldo, valor);
        Transacao nova = criarNova(tipo, nome, descricao, valor, data, categoria);
        registrar(nova, novoSaldo);
        return nova.getIdentificador();
    }

    // Sobrecarga de inserir(...) + inclusão: recebe a superclasse;
    // aceita Receita e Despesa de modo uniforme.
    public void inserir(Transacao transacao) throws ControleGastosException {
        if (transacao == null) throw new NomeInvalidoOuNuloException("Transação não informada.");
        if (procurar(transacao.getIdentificador()) != null) {
            throw new ControleGastosException(
                    "Já existe uma transação com o ID " + transacao.getIdentificador() + ".");
        }
        Categoria.Tipo tipo = tipoDe(transacao);
        validar(transacao.getNome(), transacao.getDescricao(), transacao.getCategoria(),
                transacao.getValor(), tipo);
        double novoSaldo = saldo + transacao.getEfeitoNoSaldo();
        verificarSaldo(novoSaldo, saldo, transacao.getValor());
        registrar(transacao, novoSaldo);
    }

    // ---------------------------------------------------------------- atualizar

    /** Atualiza uma transação: saldo = saldo - efeito antigo + efeito novo. O tipo não muda. */
    public void atualizar(int id, String nome, String descricao, double valor,
                          LocalDate data, Categoria categoria) throws ControleGastosException {
        Transacao atual = buscar(id);
        Categoria.Tipo tipo = tipoDe(atual);
        validar(nome, descricao, categoria, valor, tipo);

        double saldoSemAntiga = saldo - atual.getEfeitoNoSaldo();
        double novoSaldo = saldoSemAntiga + efeito(tipo, valor);
        verificarSaldo(novoSaldo, saldoSemAntiga, valor);

        // Só altera a lista e o saldo depois de todas as validações.
        Transacao substituta = recriar(atual.getIdentificador(), tipo, nome, descricao, valor, data, categoria);
        transacoes.set(transacoes.indexOf(atual), substituta);
        saldo = novoSaldo;
    }

    // ------------------------------------------------------------------ remover

    /** Remove uma transação desfazendo o seu efeito. Os IDs restantes não são renumerados. */
    public void remover(int id) throws ControleGastosException {
        Transacao atual = buscar(id);
        double novoSaldo = saldo - atual.getEfeitoNoSaldo();
        verificarSaldo(novoSaldo, saldo, atual.getValor());
        transacoes.remove(atual);
        saldo = novoSaldo;
    }

    // ---------------------------------------------------------- relatórios genéricos

    public Relatorio<Receita> relatorioReceitas() {
        Relatorio<Receita> relatorio = new Relatorio<>("Receitas da conta de " + titular);
        for (Transacao t : transacoes) {
            if (t instanceof Receita) {
                // Coerção explícita: downcast de Transacao para Receita, protegido por instanceof.
                relatorio.adicionar((Receita) t);
            }
        }
        return relatorio;
    }

    public Relatorio<Despesa> relatorioDespesas() {
        Relatorio<Despesa> relatorio = new Relatorio<>("Despesas da conta de " + titular);
        for (Transacao t : transacoes) {
            if (t instanceof Despesa) {
                // Coerção explícita: downcast de Transacao para Despesa, protegido por instanceof.
                relatorio.adicionar((Despesa) t);
            }
        }
        return relatorio;
    }

    // ------------------------------------------------------------------ extrato

    // Sobrescrita: implementa o método da interface Imprimivel.
    @Override
    public void imprimirExtrato() {
        imprimirExtrato(null, null, null, "");
    }

    // Sobrecarga: extrato filtrado por categoria.
    public void imprimirExtrato(Categoria categoria) {
        imprimirExtrato(categoria, null, null, " (categoria: " + categoria + ")");
    }

    // Sobrecarga: extrato filtrado por período (datas inclusive; null = sem limite).
    public void imprimirExtrato(LocalDate inicio, LocalDate fim) {
        imprimirExtrato(null, inicio, fim, " (período: " + inicio + " a " + fim + ")");
    }

    private void imprimirExtrato(Categoria categoria, LocalDate inicio, LocalDate fim, String filtro) {
        System.out.println("\n================ EXTRATO — " + titular + filtro + " ================");
        double acumulado = 0.0;
        for (Transacao t : transacoes) {
            acumulado += t.getEfeitoNoSaldo(); // o saldo acumulado considera TODAS as transações
            boolean categoriaOk = categoria == null
                    || t.getCategoria().getNome().equals(categoria.getNome());
            boolean dataOk = (inicio == null || !t.getData().isBefore(inicio))
                    && (fim == null || !t.getData().isAfter(fim));
            if (categoriaOk && dataOk) {
                System.out.printf(Moeda.BR, "ID %d | %-7s | %-28s | %-16s | %s | Saldo acumulado: %s%n",
                        t.getIdentificador(), t.getTipo(), t.getNome(), t.getCategoria().getNome(),
                        Moeda.formatar(t.getValor()), Moeda.formatar(acumulado));
            }
        }
        System.out.println("SALDO FINAL: " + Moeda.formatar(saldo));
        System.out.println("==========================================================");
    }

    // ------------------------------------------------------------ apoio (privado)

    /** Valida na ordem do enunciado: nome/descrição, categoria (e seu tipo), valor. */
    private void validar(String nome, String descricao, Categoria categoria, double valor,
                         Categoria.Tipo tipoEsperado) throws ControleGastosException {
        if (vazio(nome) || vazio(descricao)) {
            throw new NomeInvalidoOuNuloException();
        }
        if (categoria == null || categoria.getTipo() == null) {
            throw new CategoriaNaoDefinidaException("A transação não tem categoria definida.");
        }
        if (categoria.getTipo() != tipoEsperado) {
            throw new CategoriaNaoDefinidaException("A categoria " + categoria.getNome()
                    + " é de " + categoria.getTipo() + " e não pode ser usada em uma transação de "
                    + tipoEsperado + ".");
        }
        if (!(valor > 0)) { // também rejeita NaN
            throw new ValorInvalidoException(valor);
        }
    }

    private void verificarSaldo(double novoSaldo, double disponivel, double valor)
            throws SaldoInsuficienteException {
        if (novoSaldo < -TOLERANCIA) {
            throw new SaldoInsuficienteException(disponivel, valor);
        }
    }

    private void registrar(Transacao transacao, double novoSaldo) {
        transacoes.add(transacao);
        saldo = novoSaldo;
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private static double efeito(Categoria.Tipo tipo, double valor) {
        return tipo == Categoria.Tipo.RECEITA ? valor : -valor;
    }

    private static Categoria.Tipo tipoDe(Transacao transacao) {
        return transacao instanceof Receita ? Categoria.Tipo.RECEITA : Categoria.Tipo.DESPESA;
    }

    private Transacao criarNova(Categoria.Tipo tipo, String nome, String descricao, double valor,
                                LocalDate data, Categoria categoria) {
        return tipo == Categoria.Tipo.RECEITA
                ? new Receita(nome, descricao, valor, data, categoria)
                : new Despesa(nome, descricao, valor, data, categoria);
    }

    private Transacao recriar(int id, Categoria.Tipo tipo, String nome, String descricao, double valor,
                              LocalDate data, Categoria categoria) {
        return tipo == Categoria.Tipo.RECEITA
                ? new Receita(id, nome, descricao, valor, data, categoria)
                : new Despesa(id, nome, descricao, valor, data, categoria);
    }

    private Transacao procurar(int id) {
        for (Transacao t : transacoes) {
            if (t.getIdentificador() == id) return t;
        }
        return null;
    }

    private Transacao buscar(int id) throws TransacaoNaoEncontradaException {
        Transacao t = procurar(id);
        if (t == null) throw new TransacaoNaoEncontradaException(id);
        return t;
    }
}
