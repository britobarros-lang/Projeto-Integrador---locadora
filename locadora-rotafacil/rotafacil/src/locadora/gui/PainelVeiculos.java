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
import locadora.modelo.Caminhonete;
import locadora.modelo.Carro;
import locadora.modelo.Locadora;
import locadora.modelo.Moto;
import locadora.modelo.Van;
import locadora.modelo.Veiculo;
import locadora.persistencia.Repositorio;

/** Tela de cadastro da frota. */
class PainelVeiculos extends PainelBase {
    private static final long serialVersionUID = 1L;

    @FunctionalInterface
    private interface Fabrica {
        Veiculo criar(String placa, String modelo, int ano, int km, int kmRevisao, LocalDate dataRevisao)
                throws DadosInvalidosException;
    }

    private final Map<String, Fabrica> fabricas = new LinkedHashMap<>();
    private final JComboBox<String> cbCategoria;
    private final JTextField tfPlaca = new JTextField(8);
    private final JTextField tfModelo = new JTextField(14);
    private final JTextField tfAno = new JTextField(5);
    private final JTextField tfKm = new JTextField(7);
    private final JTextField tfKmRevisao = new JTextField(7);
    private final DefaultTableModel modeloTabela = Util.modeloTabela(
            "Categoria", "Placa", "Modelo", "Ano", "Km", "Km últ. revisão", "Situação");
    private final JTable tabela = Util.tabela(modeloTabela);
    private final transient List<Veiculo> exibidos = new ArrayList<>();

    PainelVeiculos(Locadora locadora, Repositorio repositorio) {
        super(locadora, repositorio);
        fabricas.put("Passeio", Carro::new);
        fabricas.put("Caminhonete", Caminhonete::new);
        fabricas.put("Van", Van::new);
        fabricas.put("Moto", Moto::new);
        cbCategoria = new JComboBox<>(fabricas.keySet().toArray(new String[0]));

        JButton btCadastrar = new JButton("Cadastrar");
        JButton btAlterar = new JButton("Salvar alterações do selecionado");
        JButton btRemover = new JButton("Remover selecionado");
        btCadastrar.addActionListener(e -> executar(this::cadastrar));
        btAlterar.addActionListener(e -> executar(this::alterar));
        btRemover.addActionListener(e -> executar(this::remover));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(linha(new JLabel("Categoria:"), cbCategoria, new JLabel("Placa:"), tfPlaca,
                new JLabel("Modelo:"), tfModelo, new JLabel("Ano:"), tfAno));
        form.add(linha(new JLabel("Km atual:"), tfKm, new JLabel("Km da última revisão:"), tfKmRevisao));
        form.add(linha(btCadastrar, btAlterar, btRemover));
        form.add(linha(new JLabel("Dica: ao selecionar uma linha, modelo/ano/km vão para o formulário. "
                + "Categoria e placa não mudam depois de cadastradas.")));

        tabela.getSelectionModel().addListSelectionListener(e -> {
            Veiculo v = selecionado();
            if (!e.getValueIsAdjusting() && v != null) {
                tfPlaca.setText(v.getPlaca());
                tfModelo.setText(v.getModelo());
                tfAno.setText(String.valueOf(v.getAno()));
                tfKm.setText(String.valueOf(v.getQuilometragem()));
                tfKmRevisao.setText(String.valueOf(v.getKmUltimaRevisao()));
            }
        });

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizar();
    }

    private Veiculo selecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 || linha >= exibidos.size() ? null : exibidos.get(linha);
    }

    private void cadastrar() throws Exception {
        int km = Util.inteiro("Km atual", tfKm.getText());
        int kmRevisao = tfKmRevisao.getText().trim().isEmpty() ? km : Util.inteiro("Km da última revisão", tfKmRevisao.getText());
        Veiculo v = fabricas.get((String) cbCategoria.getSelectedItem()).criar(
                tfPlaca.getText(), tfModelo.getText(), Util.inteiro("Ano", tfAno.getText()), km, kmRevisao, LocalDate.now());
        locadora.cadastrarVeiculo(v);
        salvar();
        limpar();
        atualizar();
    }

    private void alterar() throws Exception {
        Veiculo v = selecionado();
        if (v == null) {
            throw new DadosInvalidosException("Selecione um veículo na tabela.");
        }
        locadora.atualizarVeiculo(v.getPlaca(), tfModelo.getText(), Util.inteiro("Ano", tfAno.getText()),
                Util.inteiro("Km atual", tfKm.getText()));
        salvar();
        atualizar();
    }

    private void remover() throws Exception {
        Veiculo v = selecionado();
        if (v == null) {
            throw new DadosInvalidosException("Selecione um veículo na tabela.");
        }
        if (JOptionPane.showConfirmDialog(this, "Remover o veículo " + v.getPlaca() + "?", "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            locadora.removerVeiculo(v.getPlaca());
            salvar();
            limpar();
            atualizar();
        }
    }

    private void limpar() {
        tfPlaca.setText("");
        tfModelo.setText("");
        tfAno.setText("");
        tfKm.setText("");
        tfKmRevisao.setText("");
    }

    @Override
    void atualizar() {
        modeloTabela.setRowCount(0);
        exibidos.clear();
        LocalDate hoje = LocalDate.now();
        for (Veiculo v : locadora.getVeiculos()) {
            exibidos.add(v);
            modeloTabela.addRow(new Object[] {v.categoria(), v.getPlaca(), v.getModelo(), v.getAno(),
                v.getQuilometragem(), v.getKmUltimaRevisao(), v.situacao(hoje)});
        }
    }
}
