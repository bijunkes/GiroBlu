package model;

/**
 * Indica que uma operação violou uma regra de negócio do sistema, como
 * saldo insuficiente, veículo indisponível, estação sem vagas, dado
 * obrigatório não informado, etc.
 * É uma exceção não verificada RuntimeException então não precisa ser
 * declarada nos métodos. A mensagem é escrita para o usuário e pode ser
 * exibida diretamente nas telas.
 */
public class RegraDeNegocioException extends RuntimeException {

    /**
     * Cria a exceção com a mensagem que explica qual regra foi violada.
     *
     * @param message Mensagem legível adequada para exibir ao usuario
     */
    public RegraDeNegocioException(String message) {
        super(message);
    }

}
