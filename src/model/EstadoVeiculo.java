package model;

// Situações que um veículo possui
public enum EstadoVeiculo {
    DISPONIVEL,     // Em estação e pronto para usar
    EM_USO,         // Em viagem, não aparece em nenhuma estação
    EM_MANUTENCAO   // Na estação, mas indisponível para viajar
}
