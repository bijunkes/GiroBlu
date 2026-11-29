package model;

/**
 * Situações em que um veículo pode estar.
 */
public enum EstadoVeiculo {
    /** Na estação e pronto para usar. */
    DISPONIVEL,
    /** Em viagem, não aparece em nenhuma estação. */
    EM_USO,
    /** Na estação, mas indisponível para viajar. */
    EM_MANUTENCAO
}
