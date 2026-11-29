package model;

import java.math.BigDecimal;

/**
 * Bicicleta sem bateria. É a mais barata da frota e usa todas as regras básicas de Veiculo.
 */
public class BicicletaMecanica extends Veiculo {

    /**
     * Cria uma bicicleta mecânica e já guarda ela na estação.
     *
     * @param codigo Código do veículo
     * @param modelo Modelo do veículo
     * @param estacao Estação onde a bicicleta vai ficar
     */
    public BicicletaMecanica(String codigo, String modelo, Estacao estacao) {
        super(codigo, modelo, estacao);
    }

    /**
     * Valor fixo de desbloqueio: R$ 1,00.
     */
    @Override
    public BigDecimal taxaDesbloqueio() {
        return new BigDecimal("1.00");
    }

    /**
     * Valor por minuto: R$ 0,15.
     */
    @Override
    public BigDecimal valorPorMinuto() {
        return new BigDecimal("0.15");
    }

    @Override
    public TipoVeiculo tipo() {
        return TipoVeiculo.BICICLETA_MECANICA;
    }

}
