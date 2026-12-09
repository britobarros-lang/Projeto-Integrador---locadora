package locadora.gui;

import java.awt.FlowLayout;
import java.awt.Component;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import locadora.excecoes.LocadoraException;
import locadora.excecoes.PersistenciaException;
import locadora.modelo.Locadora;
import locadora.persistencia.Repositorio;

/** Base das telas: guarda o modelo e centraliza o tratamento de erros para o usuário (sem mensagens técnicas). */
abstract class PainelBase extends JPanel {
    private static final long serialVersionUID = 1L;

    @FunctionalInterface
    interface Acao {
        void executar() throws Exception;
    }

    protected final transient Locadora locadora;
    protected final transient Repositorio repositorio;

    protected PainelBase(Locadora locadora, Repositorio repositorio) {
        this.locadora = locadora;
        this.repositorio = repositorio;
    }

    /** Recarrega os dados exibidos a partir do modelo. */
    abstract void atualizar();

    /** Executa uma ação de tela; qualquer erro vira uma mensagem clara. */
    protected void executar(Acao acao) {
        try {
            acao.executar();
        } catch (LocadoraException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ocorreu um problema inesperado. Confira os dados e tente novamente.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    protected void salvar() throws PersistenciaException {
        repositorio.salvar(locadora);
    }

    protected void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Rota Fácil", JOptionPane.INFORMATION_MESSAGE);
    }

    protected static JPanel linha(Component... componentes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (Component c : componentes) {
            p.add(c);
        }
        return p;
    }
}
