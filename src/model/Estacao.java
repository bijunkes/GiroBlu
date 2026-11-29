package model;

import java.io.Serializable;
import java.util.ArrayList;

// Local onde os veículos ficam guardados - Possui número limitado de vagas.
public class Estacao implements Serializable {

    private final String nome;
    // Capacidade total
    private final int vagas;
    // Veículos que estão estação agora incluindo os que estão em manutenção
    private final ArrayList<Veiculo> veiculos = new ArrayList<>();

    public Estacao(String nome, int vagas) {
        // Validações: precisa ter nome e pelo menos uma vaga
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

    // Retorna somente os veículos que podem ser usados no momento.
    // Quem está em manutenção continua na estação, mas não aparece.
    public ArrayList<Veiculo> getDisponiveis() {
        ArrayList<Veiculo> disponiveis = new ArrayList<>();
        for (Veiculo v : veiculos) {
            if (v.getEstado() == EstadoVeiculo.DISPONIVEL) {
                disponiveis.add(v);
            }
        }
        return disponiveis;
    }

    // Há vaga livre quando existem menos veículos do que o total de vagas
    public boolean temVaga() {
        return veiculos.size() < vagas;
    }

    // Guarda um veículo na estação e recusa se estiver lotada.
    public void receber(Veiculo v) {
        if (!temVaga()) {
            throw new RegraDeNegocioException("Estação sem vagas.");
        }
        veiculos.add(v);
    }

    // Tira um veículo da estação e recusa se ele não estiver nela.
    // (remove devolve false quando o veículo não é encontrado na lista)
    public void retirar(Veiculo v) {
        if (!veiculos.remove(v)) {
            throw new RegraDeNegocioException("Veículo não está na estação.");
        }
    }

    public int getVagas() {
        return vagas;
    }

    // Vagas ainda livres = total de vagas menos os veículos que estão na estação
    public int getVagasLivres() {
        return vagas - veiculos.size();
    }

}
