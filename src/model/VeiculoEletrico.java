package model;

/**
 * Veículo movido a bateria.
 * A bateria vai de 0 a 100% e é consumida durante a viagem, de acordo com
 * o método consumoPorMinuto() de cada subclasse. O veículo só pode ser
 * liberado se tiver a carga mínima definida na constante CARGA_MINIMA.
 */
public abstract class VeiculoEletrico extends Veiculo {

    /**
     * Carga mínima da bateria em % para o veículo ser liberado.
     */
    public static final int CARGA_MINIMA = 20;
    private int bateria;

    /**
     * Cria um veículo elétrico com a carga de bateria informado.
     *
     * @param codigo Código que identifica o veículo
     * @param modelo Modelo do veículo
     * @param estacaoInicial Estação onde o veículo começa
     * @param bateria Carga inicial da bateria, de 0 a 100
     * @throws RegraDeNegocioException se a bateria estiver fora do intervalo
     *                                 de 0 a 100 ou se a estação não tiver vagas
     */
    protected VeiculoEletrico(String codigo, String modelo, Estacao estacaoInicial, int bateria) {
        super(codigo, modelo, estacaoInicial);
        if (bateria < 0 || bateria > 100) {
            estacaoInicial.retirar(this);
            throw new RegraDeNegocioException("A bateria deve estar entre 0 e 100.");
        }
        this.bateria = bateria;
    }

    /**
     * Carga atual da bateria de 0 a 100
     */
    public int getBateria() {
        return bateria;
    }

    /**
     * @throws RegraDeNegocioException se o veículo estiver disponível mas com
     *                                 a bateria abaixo da CARGA_MINIMA, além
     *                                 das condições da superclasse
     */
    @Override
    public void liberar() {
        if(getEstado() == EstadoVeiculo.DISPONIVEL && bateria < CARGA_MINIMA) {
            throw new RegraDeNegocioException("Bateria abaixo da carga mínima.");
        }
        super.liberar();
    }

    /**
     * Depois de devolvido, a bateria é reduzida em minutos * consumoPorMinuto(),
     * sem passar de 0.
     */
    @Override
    public void devolver(Estacao estacao, int minutos) {
        super.devolver(estacao, minutos);
        bateria = Math.max(0, bateria - minutos * consumoPorMinuto());
    }

    /**
     * Recarrega a bateria para 100%.
     *
     * @throws RegraDeNegocioException se o veículo estivem em uso
     */
    @Override
    public void recarregar() {
        if(getEstado() == EstadoVeiculo.EM_USO) {
            throw new RegraDeNegocioException("Não é possível recarregar veículo em uso.");
        }
        bateria = 100;
    }

    /**
     * Inclui a carga da bateria ao final.
     * Ex.: "... - bateria 80%"
     */
    @Override
    public String descricao() {
        return super.descricao() + " - bateria " + bateria + "%";
    }

    /**
     * Informa quanto da bateria é consumido por minuto.
     *
     * @return consumo em % de bateria por minuto
     */
    protected abstract int consumoPorMinuto();

}
