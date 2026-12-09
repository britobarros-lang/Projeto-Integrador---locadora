package locadora.gui;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import locadora.modelo.Cliente;
import locadora.modelo.Contrato;
import locadora.modelo.Locadora;
import locadora.modelo.Veiculo;
import locadora.persistencia.Repositorio;

/** Tela de consulta de disponibilidade e abertura de contratos. */
class PainelLocacao extends PainelBase {
    private static final long serialVersionUID = 1L;

    private final JComboBox<String> cbCategoria = new JComboBox<>(new String[] {"Todas", "Passeio", "Caminhonete", "Van", "Moto"});
    private final JTextField tfRetirada = new JTextField(Util.data(LocalDate.now()), 9);
    private final JTextField tfDevolucao = new JTextField(Util.data(LocalDate.now().plusDays(3)), 9);
    private final JTextField tfPlaca = new JTextField(8);
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JTextField tfCombustivel = new JTextField("100", 4);
    private final JCheckBox ckSeguro = new JCheckBox("Contratar seguro");
    private final DefaultTableModel modeloTabela = Util.modeloTabela("Categoria", "Placa", "Modelo", "Diária", "Habilitação exigida");
    private final JTable tabela = Util.tabela(modeloTabela);
    private final transient List<Veiculo> exibidos = new ArrayList<>();

    PainelLocacao(Locadora locadora, Repositorio repositorio) {
        super(locadora, repositorio);
        JButton btConsultar = new JButton("Consultar disponibilidade");
        JButton btAbrir = new JButton("Abrir contrato");
        btConsultar.addActionListener(e -> executar(this::consultar));
        btAbrir.addActionListener(e -> executar(this::abrir));

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int l = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && l >= 0 && l < exibidos.size()) {
                tfPlaca.setText(exibidos.get(l).getPlaca());
            }
        });

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(linha(new JLabel("Retirada:"), tfRetirada, new JLabel("Devolução prevista:"), tfDevolucao,
                new JLabel("Categoria:"), cbCategoria, btConsultar));
        form.add(linha(new JLabel("Placa (clique na tabela ou digite):"), tfPlaca, new JLabel("Cliente:"), cbCliente));
        form.add(linha(new JLabel("Combustível na retirada (%):"), tfCombustivel, ckSeguro, btAbrir));

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizar();
    }

    private void consultar() throws Exception {
        String categoria = (String) cbCategoria.getSelectedItem();
        List<Veiculo> livres = locadora.disponiveis(Util.data(tfRetirada.getText()), Util.data(tfDevolucao.getText()),
                "Todas".equals(categoria) ? null : categoria);
        modeloTabela.setRowCount(0);
        exibidos.clear();
        for (Veiculo v : livres) {
            exibidos.add(v);
            modeloTabela.addRow(new Object[] {v.categoria(), v.getPlaca(), v.getModelo(), Util.moeda(v.valorDiaria()),
                "CNH " + v.habilitacaoExigida()});
        }
        if (livres.isEmpty()) {
            aviso("Nenhum veículo disponível neste período e categoria.");
        }
    }

    private void abrir() throws Exception {
        Cliente cliente = (Cliente) cbCliente.getSelectedItem();
        if (cliente == null) {
            throw new locadora.excecoes.DadosInvalidosException("Cadastre e selecione um cliente.");
        }
        Contrato c = locadora.abrirContrato(tfPlaca.getText(), cliente.getDocumento(), Util.data(tfRetirada.getText()),
                Util.data(tfDevolucao.getText()), ckSeguro.isSelected(), Util.decimal("Combustível", tfCombustivel.getText()));
        salvar();
        aviso(c.resumo());
        tfPlaca.setText("");
        consultar();
    }

    @Override
    void atualizar() {
        Object anterior = cbCliente.getSelectedItem();
        cbCliente.removeAllItems();
        for (Cliente c : locadora.getClientes()) {
            cbCliente.addItem(c);
        }
        if (anterior != null) {
            cbCliente.setSelectedItem(anterior);
        }
    }
}
