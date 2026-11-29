import model.Persistencia;
import model.RegraDeNegocioException;
import model.Sistema;
import view.TelaPrincipal;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        Sistema sistema;
        try {
            sistema = Persistencia.carregar();
        } catch (RegraDeNegocioException e) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível abrir os dados salvos.",
                    "Falha ao carregar os dados",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new TelaPrincipal(sistema).setVisible(true));
    }

}
