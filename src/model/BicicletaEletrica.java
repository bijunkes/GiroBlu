package model;

import java.math.BigDecimal;

/**
 * Bicicleta com bateria. Tarifa intermediária e consumo de 1% por minuto.
 */
public class BicicletaEletrica extends VeiculoEletrico {

    /**
     * Cria uma bicicleta elétrica e já guarda ela na estação.
     *
     * @param codigo Código do veículo
     * @param modelo Modelo do veículo
     * @param estacao Estação onde a bicicleta vai ficar
     * @param bateria Carga inicial em %, entre 0 e 100
     */
    public BicicletaEletrica(String codigo, String modelo, Estacao estacao, int bateria) {
        super(codigo, modelo, estacao, bateria);
    }

    /**
     * Gasta 1% de bateria a cada minuto.
     */
    @Override
    protected int consumoPorMinuto() {
        return 1;
    }

    /**
     * Valor fixo de desbloqueio: R$ 2,00.
     */
    @Override
    public BigDecimal taxaDesbloqueio() {
        return new BigDecimal("2.00");
    }

    /**
     * Valor por minuto: R$ 0,30.
     */
    @Override
    public BigDecimal valorPorMinuto() {
        return new BigDecimal("0.30");
    }

    @Override
    public TipoVeiculo tipo() {
        return TipoVeiculo.BICICLETA_ELETRICA;
    }

}
