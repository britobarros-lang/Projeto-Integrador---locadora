package locadora.gui;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import locadora.excecoes.DadosInvalidosException;
import locadora.modelo.Cliente;
import locadora.modelo.Habilitacao;
import locadora.modelo.Locadora;
import locadora.modelo.PessoaFisica;
import locadora.modelo.PessoaJuridica;
import locadora.persistencia.Repositorio;

/** Tela de cadastro de clientes (pessoas e empresas). */
class PainelClientes extends PainelBase {
    private static final long serialVersionUID = 1L;

    @FunctionalInterface
    private interface Fabrica {
        Cliente criar(String nome, String documento, Habilitacao hab, LocalDate validade) throws DadosInvalidosException;
    }

    private final Map<String, Fabrica> fabricas = new LinkedHashMap<>();
    private final JComboBox<String> cbTipo;
    private final JComboBox<Habilitacao> cbHabilitacao = new JComboBox<>(Habilitacao.values());
    private final JTextField tfNome = new JTextField(18);
    private final JTextField tfDocumento = new JTextField(14);
    private final JTextField tfValidade = new JTextField(9);
    private final DefaultTableModel modeloTabela = Util.modeloTabela(
            "Tipo", "Nome / Razão social", "CPF / CNPJ", "CNH", "Validade da CNH", "Pagamento");
    private final JTable tabela = Util.tabela(modeloTabela);
    private final transient List<Cliente> exibidos = new ArrayList<>();

    PainelClientes(Locadora locadora, Repositorio repositorio) {
        super(locadora, repositorio);
        fabricas.put("Pessoa Física", PessoaFisica::new);
        fabricas.put("Pessoa Jurídica", PessoaJuridica::new);
        cbTipo = new JComboBox<>(fabricas.keySet().toArray(new String[0]));
        cbHabilitacao.setSelectedItem(Habilitacao.B);

        JButton btCadastrar = new JButton("Cadastrar");
        JButton btAlterar = new JButton("Salvar alterações do selecionado");
        JButton btRemover = new JButton("Remover selecionado");
        btCadastrar.addActionListener(e -> executar(this::cadastrar));
        btAlterar.addActionListener(e -> executar(this::alterar));
        btRemover.addActionListener(e -> executar(this::remover));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(linha(new JLabel("Tipo:"), cbTipo, new JLabel("Nome / Razão social:"), tfNome,
                new JLabel("CPF / CNPJ:"), tfDocumento));
        form.add(linha(new JLabel("CNH do condutor:"), cbHabilitacao,
                new JLabel("Validade (dd/mm/aaaa):"), tfValidade));
        form.add(linha(btCadastrar, btAlterar, btRemover));

        tabela.getSelectionModel().addListSelectionListener(e -> {
            Cliente c = selecionado();
            if (!e.getValueIsAdjusting() && c != null) {
                tfNome.setText(c.getNome());
                tfDocumento.setText(c.getDocumento());
                cbHabilitacao.setSelectedItem(c.getHabilitacao());
                tfValidade.setText(Util.data(c.getValidadeHabilitacao()));
            }
        });

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizar();
    }

    private Cliente selecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 || linha >= exibidos.size() ? null : exibidos.get(linha);
    }

    private void cadastrar() throws Exception {
        Cliente c = fabricas.get((String) cbTipo.getSelectedItem()).criar(tfNome.getText(), tfDocumento.getText(),
                (Habilitacao) cbHabilitacao.getSelectedItem(), Util.data(tfValidade.getText()));
        locadora.cadastrarCliente(c);
        salvar();
        limpar();
        atualizar();
    }

    private void alterar() throws Exception {
        Cliente c = selecionado();
        if (c == null) {
            throw new DadosInvalidosException("Selecione um cliente na tabela.");
        }
        locadora.atualizarCliente(c.getDocumento(), tfNome.getText(), (Habilitacao) cbHabilitacao.getSelectedItem(),
                Util.data(tfValidade.getText()));
        salvar();
        atualizar();
    }

    private void remover() throws Exception {
        Cliente c = selecionado();
        if (c == null) {
            throw new DadosInvalidosException("Selecione um cliente na tabela.");
        }
        if (JOptionPane.showConfirmDialog(this, "Remover o cliente " + c.getNome() + "?", "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            locadora.removerCliente(c.getDocumento());
            salvar();
            limpar();
            atualizar();
        }
    }

    private void limpar() {
        tfNome.setText("");
        tfDocumento.setText("");
        tfValidade.setText("");
    }

    @Override
    void atualizar() {
        modeloTabela.setRowCount(0);
        exibidos.clear();
        for (Cliente c : locadora.getClientes()) {
            exibidos.add(c);
            modeloTabela.addRow(new Object[] {c.tipo(), c.getNome(), c.getDocumento(), c.getHabilitacao(),
                Util.data(c.getValidadeHabilitacao()), c.condicaoPagamento()});
        }
    }
}
