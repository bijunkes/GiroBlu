package view;

import model.RegraDeNegocioException;
import model.Sistema;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

// Aba "Carteira": permite colocar crédito na carteira de um usuário.
public class PainelCarteira extends PainelBase {

    private final JTextField campoEmail = new JTextField(20);
    private final JTextField campoValor = new JTextField(8);
    // Data e hora já vêm preenchidas com o momento atual
    private final JTextField campoDataHora = new JTextField(LocalDateTime.now().format(FORMATO_DATA_HORA), 12);

    public PainelCarteira(Sistema sistema, JTextArea saida) {
        super(sistema, saida);
        // Todos os componentes em uma linha só, alinhados à esquerda
        setLayout(new FlowLayout(FlowLayout.LEFT));

        add(new JLabel("E-mail do usuário:"));
        add(campoEmail);
        add(new JLabel("Valor (R$):"));
        add(campoValor);
        add(new JLabel("Data e hora (dd/MM/yyyy HH:mm):"));
        add(campoDataHora);
        JButton botaoRecarga = new JButton("Registrar recarga");
        botaoRecarga.addActionListener(e -> registrarRecarga());
        add(botaoRecarga);
    }

    // Registra a recarga no usuário informado, salva e limpa só o campo de valor
    private void registrarRecarga() {
        try {
            // lerValor aceita vírgula ou ponto; valor zero ou negativo é recusado pela classe Recarga
            sistema.registrarRecarga(campoEmail.getText(), lerValor(campoValor.getText()), lerDataHora(campoDataHora.getText()));
            salvar();
            mostrar("Recarga registrada para " + campoEmail.getText());
            campoValor.setText("");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

}
