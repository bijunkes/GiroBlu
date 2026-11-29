package view;

import model.Sistema;

import javax.swing.*;
import java.awt.*;

// Janela principal do programa: abas com as funções no centro e uma área de texto embaixo para os resultados.
public class TelaPrincipal extends JFrame {

    public TelaPrincipal(Sistema sistema) {
        super("GiroBlu | Painel de Operação");
        // Fechar a janela encerra o programa
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        // null = centraliza a janela na tela
        setLocationRelativeTo(null);

        // Área de texto (somente leitura) onde todos os painéis mostram suas mensagens e consultas.
        // Fonte monoespaçada para as colunas do extrato ficarem alinhadas.
        JTextArea saida = new JTextArea();
        saida.setEditable(false);
        saida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        // Barra de rolagem, com altura de 150 pixels
        JScrollPane rolagem = new JScrollPane(saida);
        rolagem.setPreferredSize(new Dimension(0, 150));

        JTabbedPane abas = new JTabbedPane();

        // BorderLayout: abas ocupam o centro e a área de saída fica na parte de baixo
        setLayout(new BorderLayout());
        add(abas, BorderLayout.CENTER);
        add(rolagem, BorderLayout.SOUTH);

        // Cada aba é um painel. Todos recebem o mesmo Sistema e a mesma área de saída.
        abas.addTab("Cadastros", new PainelCadastros(sistema, saida));
        abas.addTab("Carteira", new PainelCarteira(sistema, saida));
        abas.addTab("Viagens", new PainelViagens(sistema, saida));
        abas.addTab("Manutenção", new PainelManutencao(sistema, saida));
        abas.addTab("Consultas", new PainelConsultas(sistema, saida));
    }

}
