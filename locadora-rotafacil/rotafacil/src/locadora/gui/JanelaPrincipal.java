package locadora.gui;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;

import locadora.excecoes.PersistenciaException;
import locadora.modelo.Locadora;
import locadora.persistencia.Repositorio;

/** Janela principal: uma aba para cada papel (atendente, responsável pela frota, diretoria). */
public class JanelaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    public JanelaPrincipal(Locadora locadora, Repositorio repositorio) {
        super("Rota Fácil - Locadora de Veículos");
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Veículos", new PainelVeiculos(locadora, repositorio));
        abas.addTab("Clientes", new PainelClientes(locadora, repositorio));
        abas.addTab("Locação", new PainelLocacao(locadora, repositorio));
        abas.addTab("Devolução", new PainelDevolucao(locadora, repositorio));
        abas.addTab("Manutenção", new PainelManutencao(locadora, repositorio));
        abas.addTab("Relatórios", new PainelRelatorios(locadora, repositorio));
        abas.addChangeListener(e -> ((PainelBase) abas.getSelectedComponent()).atualizar());
        add(abas);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    repositorio.salvar(locadora);
                } catch (PersistenciaException ex) {
                    JOptionPane.showMessageDialog(JanelaPrincipal.this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
                }
                dispose();
                System.exit(0);
            }
        });
        setSize(1000, 600);
        setLocationRelativeTo(null);
    }
}
