package view;

import model.RegraDeNegocioException;
import model.Sistema;

import javax.swing.*;
import java.awt.*;

// Aba "Manutenção": ações sobre um veículo escolhido pelo código.
public class PainelManutencao extends PainelBase {

    private final JTextField campoCodigo = new JTextField(10);

    public PainelManutencao(Sistema sistema, JTextArea saida) {
        super(sistema, saida);
        setLayout(new FlowLayout(FlowLayout.LEFT));

        // Um único campo de código serve para os três botões
        add(new JLabel("Código do veículo:"));
        add(campoCodigo);

        JButton botaoEnviarManutencao = new JButton("Enviar para manutenção");
        botaoEnviarManutencao.addActionListener(e -> enviarParaManutencao());
        add(botaoEnviarManutencao);

        JButton botaoConcluirManutencao = new JButton("Concluir manutenção");
        botaoConcluirManutencao.addActionListener(e -> concluirManutencao());
        add(botaoConcluirManutencao);

        JButton botaoRecarregarBateria = new JButton("Recarregar bateria");
        botaoRecarregarBateria.addActionListener(e -> recarregarBateria());
        add(botaoRecarregarBateria);
    }

    // Marca o veículo como em manutenção (não funciona se ele estiver em uso)
    private void enviarParaManutencao() {
        try {
            sistema.enviarParaManutencao(campoCodigo.getText());
            salvar();
            mostrar("Veículo " + campoCodigo.getText() + " enviado para manutenção.");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    // Devolve o veículo para o estado disponível (só funciona se ele estava em manutenção)
    private void concluirManutencao() {
        try {
            sistema.concluirManutencao(campoCodigo.getText());
            salvar();
            mostrar("Manutenção do veículo " + campoCodigo.getText() + " concluída.");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    // Leva a bateria a 100% (só vale para veículos elétricos que não estão em uso)
    private void recarregarBateria() {
        try {
            sistema.recarregarBateria(campoCodigo.getText());
            salvar();
            mostrar("Bateria do veículo " + campoCodigo.getText() + " carregada em 100%.");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

}
