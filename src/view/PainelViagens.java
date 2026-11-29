package view;

import model.RegraDeNegocioException;
import model.Sistema;
import model.Viagem;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

// Aba "Viagens": uma linha para iniciar e outra para encerrar uma viagem.
public class PainelViagens extends PainelBase {

    // Campos da linha "Iniciar". A data e hora já vêm preenchidas com o momento atual.
    private final JTextField campoEmailInicio = new JTextField(20);
    private final JTextField campoCodigoVeiculo = new JTextField(8);
    private final JTextField campoDataHoraInicio = new JTextField(LocalDateTime.now().format(FORMATO_DATA_HORA), 12);

    // Campos da linha "Encerrar"
    private final JTextField campoEmailFim = new JTextField(20);
    private final JTextField campoEstacaoDestino = new JTextField(20);
    private final JTextField campoDataHoraFim = new JTextField(LocalDateTime.now().format(FORMATO_DATA_HORA), 12);

    public PainelViagens(Sistema sistema, JTextArea saida) {
        super(sistema, saida);
        setLayout(new GridLayout(0, 1));

        // Linha de início da viagem
        JPanel linhaInicio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaInicio.add(new JLabel("Iniciar - E-mail:"));
        linhaInicio.add(campoEmailInicio);
        linhaInicio.add(new JLabel("Código de veículo:"));
        linhaInicio.add(campoCodigoVeiculo);
        linhaInicio.add(new JLabel("Data e hora (dd/MM/yyyy HH:mm):"));
        linhaInicio.add(campoDataHoraInicio);
        add(linhaInicio);
        JButton botaoIniciarViagem = new JButton("Iniciar viagem");
        botaoIniciarViagem.addActionListener(e -> iniciarViagem());
        linhaInicio.add(botaoIniciarViagem);

        // Linha de encerramento da viagem
        JPanel linhaFim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaFim.add(new JLabel("Encerrar - E-mail:"));
        linhaFim.add(campoEmailFim);
        linhaFim.add(new JLabel("Estação de destino:"));
        linhaFim.add(campoEstacaoDestino);
        linhaFim.add(new JLabel("Data e hora (dd/MM/yyyy HH:mm):"));
        linhaFim.add(campoDataHoraFim);
        add(linhaFim);
        JButton botaoEncerrarViagem = new JButton("Encerrar viagem");
        botaoEncerrarViagem.addActionListener(e -> encerrarViagem());
        linhaFim.add(botaoEncerrarViagem);

    }

    // Inicia a viagem com os dados digitados, salva e limpa e-mail e código do veículo.
    // Saldo insuficiente, veículo indisponível etc. chegam aqui como RegraDeNegocioException.
    private void iniciarViagem() {
        try {
            sistema.iniciarViagem(campoEmailInicio.getText(), campoCodigoVeiculo.getText(), lerDataHora(campoDataHoraInicio.getText()));
            salvar();
            mostrar("Viagem iniciada: Veículo " + campoCodigoVeiculo.getText() + " para " + campoEmailInicio.getText());
            campoEmailInicio.setText("");
            campoCodigoVeiculo.setText("");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    // Encerra a viagem e mostra na saída quanto tempo durou e quanto foi cobrado
    private void encerrarViagem() {
        try {
            Viagem viagem = sistema.encerrarViagem(campoEmailFim.getText(), campoEstacaoDestino.getText(), lerDataHora(campoDataHoraFim.getText()));
            salvar();
            mostrar("Duração (min): " + viagem.getDuracaoMinutos() + " | Valor (R$): " + String.format("%.2f", viagem.getValorPago()));
            campoEmailFim.setText("");
            campoEstacaoDestino.setText("");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

}
