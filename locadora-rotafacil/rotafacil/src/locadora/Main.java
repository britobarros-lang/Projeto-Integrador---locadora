package locadora;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import locadora.excecoes.PersistenciaException;
import locadora.gui.JanelaPrincipal;
import locadora.modelo.Locadora;
import locadora.persistencia.Repositorio;
import locadora.persistencia.RepositorioArquivo;

/** Ponto de entrada: carrega os dados salvos e abre a interface gráfica. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorado) {
                // usa o visual padrão do Swing
            }
            Repositorio repositorio = new RepositorioArquivo();
            Locadora locadora;
            try {
                locadora = repositorio.carregar();
            } catch (PersistenciaException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
                locadora = new Locadora();
            }
            new JanelaPrincipal(locadora, repositorio).setVisible(true);
        });
    }
}
