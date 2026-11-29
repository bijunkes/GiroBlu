package model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Local onde os veículos ficam guardados. Possui número limitado de vagas.
 */
public class Estacao implements Serializable {

    private final String nome;
    /** Capacidade total de vagas. */
    private final int vagas;
    /** Veículos que estão na estação agora, incluindo os que estão em manutenção. */
    private final ArrayList<Veiculo> veiculos = new ArrayList<>();

    /**
     * Cria uma estação.
     *
     * @param nome Nome da estação, não pode ser vazio
     * @param vagas Quantidade de vagas, precisa ser maior que zero
     * @throws RegraDeNegocioException se o nome estiver vazio ou as vagas forem zero ou negativas
     */
    public Estacao(String nome, int vagas) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Nome obrigatório.");
        }
        if (vagas <= 0) {
            throw new RegraDeNegocioException("Vagas devem ser positivas.");
        }
        this.nome = nome;
        this.vagas = vagas;
    }

    public String getNome() {
        return nome;
    }

    /**
     * Retorna somente os veículos que podem ser usados no momento.
     * Quem está em manutenção continua na estação, mas não aparece.
     *
     * @return Lista dos veículos disponíveis
     */
    public ArrayList<Veiculo> getDisponiveis() {
        ArrayList<Veiculo> disponiveis = new ArrayList<>();
        for (Veiculo v : veiculos) {
            if (v.getEstado() == EstadoVeiculo.DISPONIVEL) {
                disponiveis.add(v);
            }
        }
        return disponiveis;
    }

    /**
     * Confere se ainda tem vaga livre, ou seja, se existem menos veículos do que o total de vagas.
     *
     * @return true se tem vaga
     */
    public boolean temVaga() {
        return veiculos.size() < vagas;
    }

    /**
     * Guarda um veículo na estação.
     *
     * @param v Veículo que está chegando
     * @throws RegraDeNegocioException se a estação estiver lotada
     */
    public void receber(Veiculo v) {
        if (!temVaga()) {
            throw new RegraDeNegocioException("Estação sem vagas.");
        }
        veiculos.add(v);
    }

    /**
     * Tira um veículo da estação.
     *
     * @param v Veículo que está saindo
     * @throws RegraDeNegocioException se o veículo não estiver nesta estação
     */
    public void retirar(Veiculo v) {
        // remove devolve false quando o veículo não é encontrado na lista
        if (!veiculos.remove(v)) {
            throw new RegraDeNegocioException("Veículo não está na estação.");
        }
    }

    public int getVagas() {
        return vagas;
    }

    /**
     * Calcula as vagas ainda livres: total de vagas menos os veículos que estão na estação.
     *
     * @return Quantidade de vagas livres
     */
    public int getVagasLivres() {
        return vagas - veiculos.size();
    }

}
