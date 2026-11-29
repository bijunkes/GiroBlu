package model;

/**
 * Tipos de veículos disponíveis no sistema.
 * Cada constante sabe criar o Veiculo correspondente, o que evita que
 * quem usa o enum, como as telas de cadastro, precise conhecer as classes
 * concretas.
 */
public enum TipoVeiculo {

    /**
     * BicicletaMecanica sem bateria
     */
    BICICLETA_MECANICA("Bicicleta mecânica") {
        @Override
        public Veiculo criar(String codigo, String modelo, Estacao estacao, int bateria) {
            return new BicicletaMecanica(codigo, modelo, estacao);
        }
    },
    /**
     * BicicletaEletrica
     */
    BICICLETA_ELETRICA("Bicicleta elétrica") {
        @Override
        public Veiculo criar(String codigo, String modelo, Estacao estacao, int bateria) {
            return new BicicletaEletrica(codigo, modelo, estacao, bateria);
        }
    },
    /**
     * PatineteEletrico
     */
    PATINETE_ELETRICO("Patinete elétrico") {
        @Override
        public Veiculo criar(String codigo, String modelo, Estacao estacao, int bateria) {
            return new PatineteEletrico(codigo, modelo, estacao, bateria);
        }
    };

    /**
     * Nome exibido aos usuários.
     */
    private final String nome;

    /**
     * Associa o nome de exibição a constante.
     *
     * @param nome Nome do tipo exibido nas telas
     */
    TipoVeiculo(String nome) {
        this.nome = nome;
    }

    /**
     * Cria o veículo desse tipo na estação informada.
     *
     * @param codigo Código que identifica o veículo
     * @param modelo Modelo do veículo
     * @param estacao Estação onde o veículo começa
     * @param bateria Carga inicial da bateria, de 0 a 100. É ignorada pelos
     *                tipos sem bateria, nesse caso a bicileta mecânica
     * @return Novo veículo disponível na estação
     * @throws RegraDeNegocioException se a estação não tiver vagas ou, nos
     *                                 tipos elétricos, se a bateria for inválida
     */
    public abstract Veiculo criar(String codigo, String modelo, Estacao estacao, int bateria);

    /**
     * Retorna o nome de exibição do tipo.
     *
     * @return Nome legível do tipo
     */
    @Override
    public String toString() {
        return nome;
    }
}
