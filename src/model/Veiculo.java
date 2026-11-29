package model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Veículos são compartilhados e podem ser usados para viajar de uma
 * estação a outro.
 * Cada veículo possui um código, um modelo, a estação de início e um
 * estado, podendo ser disponível, em uso ou em manutenção. Os valores
 * cobrados (taxa de desbloqueio e valor por minuto) são definidos
 * pelas subclasses, é a partir deles que os planos calculam o preço
 * da viagem.
 */
public abstract class Veiculo implements Serializable {

    private final String codigo;
    private final String modelo;
    private Estacao estacao;
    private EstadoVeiculo estado = EstadoVeiculo.DISPONIVEL;

    /**
     * Cria o veículo, sendo inicialmente disponível, e o coloca na
     * estação inicial por meio do método Estacao.receber(Veiculo).
     *
     * @param codigo Código que identifica o veículo
     * @param modelo Modelo do veículo
     * @param estacaoInicial Estação onde o veículo começa
     */
    protected Veiculo(String codigo, String modelo, Estacao estacaoInicial) {
        this.codigo = codigo;
        this.modelo = modelo;
        estacaoInicial.receber(this);
        this.estacao = estacaoInicial;
    }

    /**
     * @return código que identifica o veículo
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * @return modelo do veículo
     */
    public String getModelo() {
        return modelo;
    }

    /**
     * @return estação onde o veículo está, ou null enquanto estiver em uso
     */
    public Estacao getEstacao() {
        return estacao;
    }

    /**
     * @return estado atual do veículo
     */
    public EstadoVeiculo getEstado() {
        return estado;
    }

    /**
     * Informa a taxa cobrada para desploquear o veículo no início da viagem.
     *
     * @return taxa de desbloqueio em reais
     */
    public abstract BigDecimal taxaDesbloqueio();

    /**
     * Informa o valor cobrado por minuto de uso .do veículo
     *
     * @return valor por minuto em reais
     */
    public abstract BigDecimal valorPorMinuto();

    /**
     * Libera o veículo para uma viagem, ele sai da estação e para para
     * o estado EM_USO
     *
     * @throws RegraDeNegocioException se o veículo não estiver disponível
     */
    public void liberar() {
        if (estado != EstadoVeiculo.DISPONIVEL) {
            throw new RegraDeNegocioException("Somente veículos disponíveis podem ser liberados.");
        }
        estacao.retirar(this);
        estacao = null;
        estado = EstadoVeiculo.EM_USO;
    }

    /**
     * Devolve o veículo em uma estação ao fim da viagem. Ele passa a ficar
     * DISPONIVEL nessa estação.
     *
     * @param estacao Estação onde o veículo é devolvido
     * @param minutos Duração da viagem em minutos
     * @throws RegraDeNegocioException se o veículo não estiver sendo usado,
     *                                 se os minutos forem negativos ou se
     *                                 a estação não tiver vagas
     */
    public void devolver(Estacao estacao, int minutos) {
        if (estado != EstadoVeiculo.EM_USO) {
            throw new RegraDeNegocioException("Veículo não está em uso");
        }
        if (minutos < 0) {
            throw new RegraDeNegocioException("Minutos não podem ser negativos");
        }
        estacao.receber(this);
        this.estacao = estacao;
        estado = EstadoVeiculo.DISPONIVEL;
    }

    /**
     * Envia o veículo para manutenção e passa para o estado EM_MANUTENCAO
     *
     * @throws RegraDeNegocioException se o veículo estiver em uso
     */
    public void enviarParaManutencao() {
        if (estado == EstadoVeiculo.EM_USO) {
            throw new RegraDeNegocioException("Veículos em uso não podem ir para manutenção.");
        }
        estado = EstadoVeiculo.EM_MANUTENCAO;
    }

    /**
     * Conclui a manutenção e torna o veículo DISPONIVEL novamente.
     *
     * @throws RegraDeNegocioException se o veículo não estiver em manutenção
     */
    public void concluirManutencao() {
        if (estado != EstadoVeiculo.EM_MANUTENCAO) {
            throw new RegraDeNegocioException("Veículo não está em manutenção");
        }
        estado = EstadoVeiculo.DISPONIVEL;
    }

    /**
     * Indica se o veículo concede desconto aos usuário do plano Universitario.
     * Por padrão ele concede, as subclasses que não concedem sobrescrevem
     * esse método.
     *
     * @return true se concede desconto universitário
     */
    public boolean concedeDescontoUniversitario() {
        return true;
    }

    /**
     * Informa o tipo do veículo.
     *
     * @return tipo do veículo
     */
    public abstract TipoVeiculo tipo();

    /**
     * Monta uma descrição do veículo para exibir, no formato
     * "tipo código - modelo"
     *
     * @return descrição do veículo
     */
    public String descricao() {
        return tipo() + " " + codigo + " - " + modelo;
    }

    /**
     * Recarrega a bateria do veículo. Veículos que não têm bateria não
     * implementam esse método.
     *
     * @throws RegraDeNegocioException sempre, a não ser que a subclasse
     *                                 sobrescreva o método
     */
    public void recarregar() {
        throw new RegraDeNegocioException("Este veículo não possui bateria.");
    }

}