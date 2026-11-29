package view;

import model.RegraDeNegocioException;
import model.Sistema;

import javax.swing.*;
import java.awt.*;

// Aba "Consultas": só lê informações do sistema, por isso nenhuma consulta chama salvar().
// Os resultados aparecem na área de texto da parte de baixo da janela.
public class PainelConsultas extends PainelBase {

    private final JTextField campoEstacao = new JTextField(14);
    private final JTextField campoEmailExtrato = new JTextField(20);
    private final JTextField campoDataInicial = new JTextField(10);
    private final JTextField campoDataFinal = new JTextField(10);

    public PainelConsultas(Sistema sistema, JTextArea saida) {
        super(sistema, saida);
        setLayout(new BorderLayout());
        // As linhas ficam presas ao topo do painel
        add(criarLinhasConsultas(), BorderLayout.NORTH);
    }

    // Monta o painel com as três linhas de consulta
    private JPanel criarLinhasConsultas() {
        JPanel linhas = new JPanel(new GridLayout(0, 1));

        // Linha 1: veículos disponíveis em uma estação
        JPanel linhaDisponiveis = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaDisponiveis.add(new JLabel("Veículos disponíveis - Estação:"));
        linhaDisponiveis.add(campoEstacao);
        JButton botaoConsultarDisponiveis = new JButton("Consultar");
        botaoConsultarDisponiveis.addActionListener(e -> consultarDisponiveis());
        linhaDisponiveis.add(botaoConsultarDisponiveis);
        linhas.add(linhaDisponiveis);

        // Linha 2: extrato de um usuário
        JPanel linhaExtrato = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaExtrato.add(new JLabel("Extrato - E-mail:"));
        linhaExtrato.add(campoEmailExtrato);
        JButton botaoEmitirExtrato = new JButton("Emitir extrato");
        botaoEmitirExtrato.addActionListener(e -> emitirExtrato());
        linhaExtrato.add(botaoEmitirExtrato);
        linhas.add(linhaExtrato);

        // Linha 3: faturamento em um período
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

    // Lista os veículos disponíveis da estação digitada
    private void consultarDisponiveis() {
        try {
            mostrar(sistema.consultarDisponiveis(campoEstacao.getText()));
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    // Mostra o extrato do usuário cujo e-mail foi digitado
    private void emitirExtrato() {
        try {
            mostrar(sistema.emitirExtrato(campoEmailExtrato.getText()));
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    // Mostra quantas viagens e quanto foi faturado por tipo de veículo entre as duas datas
    private void consultarFaturamento() {
        try {
            mostrar(sistema.consultarFaturamento(lerData(campoDataInicial.getText()), lerData(campoDataFinal.getText())));
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

}
