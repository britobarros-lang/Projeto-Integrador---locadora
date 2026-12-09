package locadora.gui;

import java.awt.BorderLayout;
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
import locadora.modelo.Contrato;
import locadora.modelo.Locadora;
import locadora.modelo.StatusContrato;
import locadora.persistencia.Repositorio;

/** Tela de devolução, avarias e consulta de contratos. */
class PainelDevolucao extends PainelBase {
    private static final long serialVersionUID = 1L;

    private final JTextField tfData = new JTextField(Util.data(LocalDate.now()), 9);
    private final JTextField tfKm = new JTextField(7);
    private final JTextField tfCombustivel = new JTextField("100", 4);
    private final JTextField tfAvaria = new JTextField(20);
    private final JTextField tfValorAvaria = new JTextField(7);
    private final DefaultTableModel modeloTabela = Util.modeloTabela(
            "Nº", "Veículo", "Cliente", "Retirada", "Prevista", "Devolução", "Situação", "Valor");
    private final JTable tabela = Util.tabela(modeloTabela);
    private final transient List<Contrato> exibidos = new ArrayList<>();

    PainelDevolucao(Locadora locadora, Repositorio repositorio) {
        super(locadora, repositorio);
        JButton btDevolver = new JButton("Registrar devolução");
        JButton btAvaria = new JButton("Registrar avaria");
        JButton btDetalhes = new JButton("Ver detalhes do contrato");
        btDevolver.addActionListener(e -> executar(this::devolver));
        btAvaria.addActionListener(e -> executar(this::avaria));
        btDetalhes.addActionListener(e -> executar(() -> aviso(selecionado().resumo())));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(linha(new JLabel("Selecione o contrato na tabela e informe:"), new JLabel("Data da devolução:"), tfData,
                new JLabel("Km na devolução:"), tfKm, new JLabel("Combustível (%):"), tfCombustivel, btDevolver));
        form.add(linha(new JLabel("Avaria - descrição:"), tfAvaria, new JLabel("Valor (R$):"), tfValorAvaria,
                btAvaria, btDetalhes));

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizar();
    }

    private Contrato selecionado() throws DadosInvalidosException {
        int l = tabela.getSelectedRow();
        if (l < 0 || l >= exibidos.size()) {
            throw new DadosInvalidosException("Selecione um contrato na tabela.");
        }
        return exibidos.get(l);
    }

    private void devolver() throws Exception {
        Contrato c = selecionado();
        locadora.registrarDevolucao(c.getNumero(), Util.data(tfData.getText()), Util.inteiro("Km na devolução", tfKm.getText()),
                Util.decimal("Combustível", tfCombustivel.getText()));
        salvar();
        atualizar();
        String extra = c.getVeiculo().isEmManutencao()
                ? "\n\nAtenção: o veículo atingiu a revisão e foi retirado da disponibilidade." : "";
        aviso(c.resumo() + extra);
    }

    private void avaria() throws Exception {
        Contrato c = selecionado();
        locadora.registrarAvaria(c.getNumero(), tfAvaria.getText(), Util.decimal("Valor da avaria", tfValorAvaria.getText()));
        salvar();
        tfAvaria.setText("");
        tfValorAvaria.setText("");
        atualizar();
    }

    @Override
    void atualizar() {
        modeloTabela.setRowCount(0);
        exibidos.clear();
        for (Contrato c : locadora.getContratos()) {
            exibidos.add(c);
            modeloTabela.addRow(new Object[] {c.getNumero(), c.getVeiculo().getPlaca(), c.getCliente().getNome(),
                Util.data(c.getRetirada()), Util.data(c.getDevolucaoPrevista()), Util.data(c.getDevolucaoReal()),
                c.getStatus() == StatusContrato.ABERTO ? "Aberto" : "Encerrado", Util.moeda(c.getValorCobrado())});
        }
    }
}
