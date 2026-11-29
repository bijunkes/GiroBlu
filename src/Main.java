import model.Persistencia;
import model.RegraDeNegocioException;
import model.Sistema;
import view.TelaPrincipal;

import javax.swing.*;

// Classe de entrada do programa: carrega os dados salvos e abre a janela principal.
public class Main {

    public static void main(String[] args) {
        Sistema sistema;
        try {
            // Lê o arquivo sistema.bin. Se ele não existir (primeira execução), vem um Sistema vazio.
            sistema = Persistencia.carregar();
        } catch (RegraDeNegocioException e) {
            // Se o arquivo existir mas não puder ser lido, avisa o usuário e encerra o programa.
            JOptionPane.showMessageDialog(null,
                    "Não foi possível abrir os dados salvos.",
                    "Falha ao carregar os dados",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        // O Swing deve criar a interface na sua própria thread, por isso o invokeLater.
        SwingUtilities.invokeLater(() -> new TelaPrincipal(sistema).setVisible(true));
    }

}
