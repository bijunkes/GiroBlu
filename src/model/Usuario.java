package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Usuário possui conta, Plano e histório de lançamentos.
 * O saldo começa zerado e é sempre igual a soma dos lançamentos. Recargas
 * somam e viagens subtraem.
 * Cada usuário pode ter no máximo uma viagem em andamento.
 */
public class Usuario implements Serializable {

    private String nome;
    private String email;
    private BigDecimal saldo;
    private Plano plano;
    private Viagem viagemAtual;
    private final ArrayList<Lancamento> lancamentos = new ArrayList<>();

    /**
     * Cria um usuário com zado zero se sem viagens.
     *
     * @param nome Nome do usuário não pode esr nulo nem vazio
     * @param email Email do usuário não pode ser nulo nem vazio
     * @param plano Plano contratado não pode ser nulo
     * @throws RegraDeNegocioException se algum paramentro for nulo ou no
     *                                 caso de nome e email vazio
     */
    public Usuario(String nome, String email, Plano plano) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Nome obrigatório.");
        }
        if (email == null || email.isBlank()) {
            throw new RegraDeNegocioException("Email obrigatório.");
        }
        if (plano == null) {
            throw new RegraDeNegocioException("Plano obrigatório.");
        }
        this.nome = nome;
        this.email = email;
        this.saldo = BigDecimal.ZERO;
        this.plano = plano;
    }

    /**
     * @return nome do usuário
     */
    public String getNome() { return nome; }

    /**
     * @return email do usuário
     */
    public String getEmail() { return email; }

    /**
     * @return saldo atual em reais resultando da soma de todos os lançamentos
     */
    public BigDecimal getSaldo() {
        return saldo;
    }

    /**
     * @return plano contratado que define como as viagens são cobradas
     */
    public Plano getPlano() {
        return plano;
    }

    /**
     * @return viagem em andamento ou null se bão houver
     */
    public Viagem getViagemAtual() {
        return viagemAtual;
    }

    /**
     * Soma o valor do lançamento ao saldo e adiciona no histórico.
     * O valor é somado com sinal. Créditos aumentam e débitos diminuem
     * o saldo.
     *
     * @param lancamento Lançamento a ser registrado
     */
    private void lancar(Lancamento lancamento) {
        saldo = saldo.add(lancamento.getValor());
        lancamentos.add(lancamento);
    }

    /**
     * Adiciona crédito ao saldo registrando uma Recarga no extrato.
     *
     * @param valor Valor em reais deve ser positivo
     * @param dataHora Data e hora da recarga
     * @throws RegraDeNegocioException se o valor ou a data e hora forem nulos
     *                                 ou se nao for positivo
     */
    public void recarregar(BigDecimal valor, LocalDateTime dataHora) {
        Recarga recarga = new Recarga(valor, dataHora);
        lancar(recarga);
    }

    /**
     * Conclui a viagem em andamento debitando o saldo do usuário, e a registra
     * no extrato e deixa o usuário sem viagem atual. É chamado por Viagem.encerrar().
     *
     * @param viagem Viagem a concluir deve ser a viagem atual do usuário
     * @throws RegraDeNegocioException se a viagem não for a que está em andamento
     */
    public void concluirViagem(Viagem viagem) {
        if (viagem != viagemAtual) {
            throw new RegraDeNegocioException("Esta não é a viagem em andamento do usuário.");
        }
        lancar(viagem);
        viagemAtual = null;
    }

    /**
     * Indica se o usuário está em viagem.
     *
     * @return true se tem uma viagem em andamento
     */
    public boolean temViagemEmAndamento() {
        return viagemAtual != null;
    }

    /**
     * Registra a viagem como a viagem em andamento do usuário. É chamado
     * pelo construtor de Viagem.
     *
     * @param viagem Viagem que acabou de começar
     */
    public void definirViagemAtual(Viagem viagem) {
        this.viagemAtual = viagem;
    }

    /**
     * Montra o extrato da conta com todos os lançamentos em ordem
     * cronológica.
     *
     * @return texto do extrato, uma linha por lançamento, ou "Nenhum
     *         lançamento" se não houver nenhum
     */
    public String emitirExtrato() {
        if (lancamentos.isEmpty()) {
            return "Nenhum lançamento";
        }

        ArrayList<Lancamento> ordenados = new ArrayList<>(lancamentos);
        ordenados.sort(Comparator.comparing(Lancamento::getDataHora));

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder extrato = new StringBuilder();
        BigDecimal saldoAtual = BigDecimal.ZERO;

        for (Lancamento l : ordenados) {
            saldoAtual = saldoAtual.add(l.getValor());

            String tipo;
            if (l.getValor().signum() >= 0) {
                tipo = "C";
            } else {
                tipo = "D";
            }

            extrato.append(l.getDataHora().format(formato));
            extrato.append(" | ");
            extrato.append(l.getDescricao());
            extrato.append(" | ");
            extrato.append(tipo);
            extrato.append(" R$ ");
            extrato.append(String.format("%.2f", l.getValor().abs()));
            extrato.append(" | Saldo: R$ ");
            extrato.append(String.format("%.2f", saldoAtual));
            extrato.append("\n");
        }

        return extrato.toString();
    }

}
