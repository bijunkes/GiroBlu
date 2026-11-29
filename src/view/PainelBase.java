package view;

import model.Persistencia;
import model.RegraDeNegocioException;
import model.Sistema;

import javax.swing.*;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Classe pai de todos os painéis. Reúne o que eles têm em comum:
// acesso ao Sistema, escrita na área de saída, exibição de erros, salvamento e leitura dos campos digitados.
public abstract class PainelBase extends JPanel {

    // Formato esperado para data e hora digitadas, ex.: 20/11/2026 10:00
    protected static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    protected final Sistema sistema;
    // Área de texto compartilhada, na parte de baixo da janela
    private final JTextArea saida;

    protected PainelBase(Sistema sistema, JTextArea saida) {
        this.sistema = sistema;
        this.saida = saida;
    }

    // Escreve um texto na área de saída, substituindo o que estava lá
    protected void mostrar(String texto) {
        saida.setText(texto);
    }

    // Mostra a mensagem da regra violada em uma janelinha de aviso
    protected void mostrarErro(RegraDeNegocioException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    // Grava todos os dados em arquivo. Os painéis chamam depois de cada operação que alterou algo.
    protected void salvar() {
        Persistencia.salvar(sistema);
    }

    // Converte o texto digitado em data e hora. Se o formato estiver errado, lança erro com instrução.
    protected LocalDateTime lerDataHora(String texto) {
        try {
            // trim() remove espaços sobrando no começo e no fim
            return LocalDateTime.parse(texto.trim(), FORMATO_DATA_HORA);
        } catch (DateTimeException e) {
            throw new RegraDeNegocioException("Data e hora inválidas. Use o formato dd/MM/yyyy HH:mm.");
        }
    }

    // Converte o texto digitado em número inteiro
    protected int lerInteiro(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraDeNegocioException("Informe um número inteiro válido.");
        }
    }

    // Formato esperado para data sem hora, ex.: 20/11/2026
    protected static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Converte o texto digitado em data (sem hora)
    protected LocalDate lerData(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO_DATA);
        } catch (DateTimeException e) {
            throw new RegraDeNegocioException("Data inválida. Use o formato dd/MM/yyyy.");
        }
    }

    // Converte o texto digitado em valor em reais. Aceita vírgula ou ponto como separador decimal.
    protected BigDecimal lerValor(String texto) {
        try {
            // BigDecimal só entende ponto, então a vírgula é trocada antes
            return new BigDecimal(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new RegraDeNegocioException("Informe um valor válido, por exemplo 50,00.");
        }
    }

}
