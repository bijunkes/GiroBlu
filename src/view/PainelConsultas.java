package view;

import model.RegraDeNegocioException;
import model.Sistema;

import javax.swing.*;
import java.awt.*;

public class PainelConsultas extends PainelBase {

    private final JTextField campoEstacao = new JTextField(14);
    private final JTextField campoEmailExtrato = new JTextField(20);
    private final JTextField campoDataInicial = new JTextField(10);
    private final JTextField campoDataFinal = new JTextField(10);

    public PainelConsultas(Sistema sistema, JTextArea saida) {
        super(sistema, saida);
        setLayout(new BorderLayout());
        add(criarLinhasConsultas(), BorderLayout.NORTH);
    }

    private JPanel criarLinhasConsultas() {
        JPanel linhas = new JPanel(new GridLayout(0, 1));

        JPanel linhaDisponiveis = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaDisponiveis.add(new JLabel("Veículos disponíveis - Estação:"));
        linhaDisponiveis.add(campoEstacao);
        JButton botaoConsultarDisponiveis = new JButton("Consultar");
        botaoConsultarDisponiveis.addActionListener(e -> consultarDisponiveis());
        linhaDisponiveis.add(botaoConsultarDisponiveis);
        linhas.add(linhaDisponiveis);

        JPanel linhaExtrato = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaExtrato.add(new JLabel("Extrato - E-mail:"));
        linhaExtrato.add(campoEmailExtrato);
        JButton botaoEmitirExtrato = new JButton("Emitir extrato");
        botaoEmitirExtrato.addActionListener(e -> emitirExtrato());
        linhaExtrato.add(botaoEmitirExtrato);
        linhas.add(linhaExtrato);

        JPanel linhaFaturamento = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaFaturamento.add(new JLabel("Faturamento - de (dd/MM/yyyy):"));
        linhaFaturamento.add(campoDataInicial);
        linhaFaturamento.add(new JLabel("até:"));
        linhaFaturamento.add(campoDataFinal);
        JButton botaoConsultarFaturamento = new JButton("Consultar");
        botaoConsultarFaturamento.addActionListener(e -> consultarFaturamento());
        linhaFaturamento.add(botaoConsultarFaturamento);
        linhas.add(linhaFaturamento);

        return linhas;
    }

    private void consultarDisponiveis() {
        try {
            mostrar(sistema.consultarDisponiveis(campoEstacao.getText()));
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    private void emitirExtrato() {
        try {
            mostrar(sistema.emitirExtrato(campoEmailExtrato.getText()));
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    private void consultarFaturamento() {
        try {
            mostrar(sistema.consultarFaturamento(lerData(campoDataInicial.getText()), lerData(campoDataFinal.getText())));
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

}