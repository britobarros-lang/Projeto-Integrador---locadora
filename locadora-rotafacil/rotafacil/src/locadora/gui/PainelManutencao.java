package locadora.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import locadora.excecoes.DadosInvalidosException;
import locadora.modelo.Locadora;
import locadora.modelo.Revisao;
import locadora.modelo.Veiculo;
import locadora.persistencia.Repositorio;

/** Tela do responsável pela frota: veículos que precisam de revisão e histórico de revisões. */
class PainelManutencao extends PainelBase {
    private static final long serialVersionUID = 1L;

    private final JTextField tfData = new JTextField(Util.data(LocalDate.now()), 9);
    private final JTextField tfObservacao = new JTextField(22);
    private final DefaultTableModel modeloPendentes = Util.modeloTabela(
            "Placa", "Modelo", "Km atual", "Km últ. revisão", "Data últ. revisão", "Situação");
    private final JTable tabelaPendentes = Util.tabela(modeloPendentes);
    private final DefaultTableModel modeloHistorico = Util.modeloTabela("Placa", "Data", "Km", "Observação");
    private final JTable tabelaHistorico = Util.tabela(modeloHistorico);
    private final transient List<Veiculo> exibidos = new ArrayList<>();

    PainelManutencao(Locadora locadora, Repositorio repositorio) {
        super(locadora, repositorio);
        JButton btEnviar = new JButton("Enviar para manutenção");
        JButton btConcluir = new JButton("Concluir revisão");
        btEnviar.addActionListener(e -> executar(this::enviar));
        btConcluir.addActionListener(e -> executar(this::concluir));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(linha(new JLabel("Veículos que precisam de revisão ou estão em manutenção (selecione um):")));
        form.add(linha(btEnviar, new JLabel("Data da revisão:"), tfData, new JLabel("Observação:"), tfObservacao, btConcluir));

        JPanel centro = new JPanel(new GridLayout(2, 1));
        centro.add(new JScrollPane(tabelaPendentes));
        JPanel historico = new JPanel(new BorderLayout());
        historico.add(new JLabel(" Histórico de revisões concluídas"), BorderLayout.NORTH);
        historico.add(new JScrollPane(tabelaHistorico), BorderLayout.CENTER);
        centro.add(historico);

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        atualizar();
    }

    private Veiculo selecionado() throws DadosInvalidosException {
        int l = tabelaPendentes.getSelectedRow();
        if (l < 0 || l >= exibidos.size()) {
            throw new DadosInvalidosException("Selecione um veículo na tabela.");
        }
        return exibidos.get(l);
    }

    private void enviar() throws Exception {
        locadora.enviarParaManutencao(selecionado().getPlaca());
        salvar();
        atualizar();
    }

    private void concluir() throws Exception {
        locadora.concluirRevisao(selecionado().getPlaca(), Util.data(tfData.getText()), tfObservacao.getText());
        salvar();
        tfObservacao.setText("");
        atualizar();
    }

    @Override
    void atualizar() {
        modeloPendentes.setRowCount(0);
        exibidos.clear();
        LocalDate hoje = LocalDate.now();
        for (Veiculo v : locadora.veiculosParaManutencao(hoje)) {
            exibidos.add(v);
            modeloPendentes.addRow(new Object[] {v.getPlaca(), v.getModelo(), v.getQuilometragem(), v.getKmUltimaRevisao(),
                Util.data(v.getDataUltimaRevisao()), v.situacao(hoje)});
        }
        modeloHistorico.setRowCount(0);
        for (Revisao r : locadora.getRevisoes()) {
            modeloHistorico.addRow(new Object[] {r.getPlaca(), Util.data(r.getData()), r.getQuilometragem(), r.getObservacao()});
        }
    }
}
