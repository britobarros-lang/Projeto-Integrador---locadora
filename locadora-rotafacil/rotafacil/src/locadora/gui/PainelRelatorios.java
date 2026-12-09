package locadora.gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import locadora.modelo.Locadora;
import locadora.persistencia.Repositorio;

/** Tela da diretoria: faturamento por período e por categoria. */
class PainelRelatorios extends PainelBase {
    private static final long serialVersionUID = 1L;

    private final JTextField tfInicio = new JTextField(Util.data(LocalDate.now().withDayOfMonth(1)), 9);
    private final JTextField tfFim = new JTextField(Util.data(LocalDate.now()), 9);
    private final JTextArea saida = new JTextArea();

    PainelRelatorios(Locadora locadora, Repositorio repositorio) {
        super(locadora, repositorio);
        JButton btGerar = new JButton("Gerar relatório de faturamento");
        btGerar.addActionListener(e -> executar(() ->
                saida.setText(locadora.relatorioFaturamento(Util.data(tfInicio.getText()), Util.data(tfFim.getText())).texto())));
        saida.setEditable(false);
        saida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        setLayout(new BorderLayout());
        add(linha(new JLabel("De:"), tfInicio, new JLabel("Até:"), tfFim, btGerar), BorderLayout.NORTH);
        add(new JScrollPane(saida), BorderLayout.CENTER);
    }

    @Override
    void atualizar() {
        // o relatório só é gerado sob demanda
    }
}
