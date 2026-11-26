package view;

import model.Sistema;

import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal(Sistema sistema) {
        super("GiroBlu | Painel de Operação");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        JTextArea saida = new JTextArea();
        saida.setEditable(false);
        saida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane rolagem = new JScrollPane(saida);
        rolagem.setPreferredSize(new Dimension(0, 150));

        JTabbedPane abas = new JTabbedPane();

        setLayout(new BorderLayout());
        add(abas, BorderLayout.CENTER);
        add(rolagem, BorderLayout.SOUTH);

        abas.addTab("Cadastros", new PainelCadastros(sistema, saida));
        abas.addTab("Carteira", new PainelCarteira(sistema, saida));
        abas.addTab("Viagens", new PainelViagens(sistema, saida));
        abas.addTab("Manutenção", new PainelManutencao(sistema, saida));
        abas.addTab("Consultas", new PainelConsultas(sistema, saida));
    }

}
