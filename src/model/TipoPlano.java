package model;

/**
 * Tipos de plano disponíveis no sistema.
 * Cada constante sabe criar a implementação de Plano, o que evita que
 * quem usa o enum precise conhecer as classes concretas.
 */
public enum TipoPlano {

    /**
     * Plano Avulso pago por viagem.
     */
    AVULSO("Avulso") {
        @Override
        public Plano criar() {
            return new Avulso();
        }
    },
    /**
     * Plano Mensal com minutos gratuitos por viagem.
     */
    MENSAL("Mensal") {
        @Override
        public Plano criar() {
            return new Mensal();
        }
    },
    /**
     * Plano Universitario com desconto para estudantes
     */
    UNIVERSITARIO("Universitário") {
        @Override
        public Plano criar() {
            return new Universitario();
        }
    };

    /**
     * Nome exibido aos usuários.
     */
    private final String nome;

    /**
     * Associa o nome de exebição a constante.
     *
     * @param nome Nome do plano exibido nas telas
     */
    private TipoPlano(String nome) {
        this.nome = nome;
    }

    /**
     * Cria uma nova instância do plano do tipo correspondente.
     *
     * @return Nova instânica de Plano desse tipo
     */
    public abstract Plano criar();

    /**
     * Retorna o nome de exibição do plano.
     *
     * @return Nome legível do plano
     */
    @Override
    public String toString() {
        return nome;
    }

}