package locadora.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import locadora.excecoes.DadosInvalidosException;
import locadora.excecoes.HabilitacaoInvalidaException;
import locadora.excecoes.LocadoraException;
import locadora.excecoes.RegistroEmUsoException;
import locadora.excecoes.VeiculoIndisponivelException;

/** Agregado raiz: frota, clientes, contratos e revisões, com todas as regras de negócio. */
public class Locadora implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Veiculo> veiculos = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Contrato> contratos = new ArrayList<>();
    private final List<Revisao> revisoes = new ArrayList<>();
    private int proximoNumeroContrato = 1;

    // ---------------- frota ----------------
    public void cadastrarVeiculo(Veiculo v) throws DadosInvalidosException {
        if (buscarVeiculo(v.getPlaca()) != null) {
            throw new DadosInvalidosException("Já existe um veículo cadastrado com a placa " + v.getPlaca() + ".");
        }
        veiculos.add(v);
    }

    public Veiculo buscarVeiculo(String placa) {
        if (placa == null) return null;
        String p = placa.trim().toUpperCase().replace("-", "");
        for (Veiculo v : veiculos) {
            if (v.getPlaca().equals(p)) return v;
        }
        return null;
    }

    public void atualizarVeiculo(String placa, String modelo, int ano, int km) throws LocadoraException {
        Veiculo v = exigirVeiculo(placa);
        v.setModelo(modelo);
        v.setAno(ano);
        v.setQuilometragem(km);
    }

    public void removerVeiculo(String placa) throws LocadoraException {
        Veiculo v = exigirVeiculo(placa);
        for (Contrato c : contratos) {
            if (c.getVeiculo() == v && c.getStatus() == StatusContrato.ABERTO) {
                throw new RegistroEmUsoException("Não é possível remover o veículo " + v.getPlaca()
                        + ": ele possui o contrato #" + c.getNumero() + " em aberto.");
            }
        }
        veiculos.remove(v);
    }

    // ---------------- clientes ----------------
    public void cadastrarCliente(Cliente c) throws DadosInvalidosException {
        if (buscarCliente(c.getDocumento()) != null) {
            throw new DadosInvalidosException("Já existe um cliente cadastrado com este documento.");
        }
        clientes.add(c);
    }

    public Cliente buscarCliente(String documento) {
        if (documento == null) return null;
        String d = documento.replaceAll("[^0-9]", "");
        for (Cliente c : clientes) {
            if (c.getDocumento().equals(d)) return c;
        }
        return null;
    }

    public void atualizarCliente(String documento, String nome, Habilitacao hab, LocalDate validade)
            throws LocadoraException {
        Cliente c = exigirCliente(documento);
        c.setNome(nome);
        c.setHabilitacao(hab);
        c.setValidadeHabilitacao(validade);
    }

    public void removerCliente(String documento) throws LocadoraException {
        Cliente cli = exigirCliente(documento);
        for (Contrato c : contratos) {
            if (c.getCliente() == cli && c.getStatus() == StatusContrato.ABERTO) {
                throw new RegistroEmUsoException("Não é possível remover o cliente " + cli.getNome()
                        + ": ele possui o contrato #" + c.getNumero() + " em aberto.");
            }
        }
        clientes.remove(cli);
    }

    // ---------------- locação ----------------
    /** Veículos livres (sem manutenção e sem contrato sobreposto) no período e categoria. Categoria nula = todas. */
    public List<Veiculo> disponiveis(LocalDate inicio, LocalDate fim, String categoria) throws DadosInvalidosException {
        if (inicio == null || fim == null || !fim.isAfter(inicio)) {
            throw new DadosInvalidosException("Período inválido: a data final deve ser posterior à inicial.");
        }
        List<Veiculo> resultado = new ArrayList<>();
        for (Veiculo v : veiculos) {
            if (categoria != null && !v.categoria().equalsIgnoreCase(categoria)) continue;
            if (!v.isDisponivelParaLocacao(inicio)) continue;
            if (contratoConflitante(v, inicio, fim) != null) continue;
            resultado.add(v);
        }
        return resultado;
    }

    public Contrato abrirContrato(String placa, String documentoCliente, LocalDate retirada, LocalDate devolucaoPrevista,
                                  boolean seguro, double combustivelRetirada) throws LocadoraException {
        Veiculo v = exigirVeiculo(placa);
        Cliente cli = exigirCliente(documentoCliente);
        if (retirada == null || devolucaoPrevista == null || !devolucaoPrevista.isAfter(retirada)) {
            throw new DadosInvalidosException("A devolução prevista deve ser posterior à data de retirada.");
        }
        if (v.isEmManutencao()) {
            throw new VeiculoIndisponivelException("O veículo " + v.getPlaca() + " está em manutenção e não pode ser alugado.");
        }
        if (v.precisaRevisao(retirada)) {
            throw new VeiculoIndisponivelException("O veículo " + v.getPlaca()
                    + " precisa de revisão (" + v.motivoRevisao(retirada) + ") e não pode ser alugado.");
        }
        Contrato conflito = contratoConflitante(v, retirada, devolucaoPrevista);
        if (conflito != null) {
            throw new VeiculoIndisponivelException("O veículo " + v.getPlaca()
                    + " já está alugado no período (contrato #" + conflito.getNumero() + ").");
        }
        if (!cli.getHabilitacao().cobre(v.habilitacaoExigida())) {
            throw new HabilitacaoInvalidaException("A habilitação categoria " + cli.getHabilitacao()
                    + " não permite conduzir este veículo (" + v.categoria() + " exige categoria "
                    + v.habilitacaoExigida() + ").");
        }
        if (cli.getValidadeHabilitacao().isBefore(devolucaoPrevista)) {
            throw new HabilitacaoInvalidaException("A habilitação do condutor vence antes do fim da locação (validade: "
                    + cli.getValidadeHabilitacao() + "). Renove a CNH.");
        }
        double desconto = cli.percentualDesconto(contarEncerrados(cli));
        Contrato c = new Contrato(proximoNumeroContrato, v, cli, retirada, devolucaoPrevista, seguro,
                combustivelRetirada, desconto);
        proximoNumeroContrato++;
        contratos.add(c);
        return c;
    }

    public Contrato registrarDevolucao(int numero, LocalDate data, int km, double combustivel) throws LocadoraException {
        Contrato c = exigirContrato(numero);
        c.encerrar(data, km, combustivel);
        if (c.getVeiculo().precisaRevisao(data)) {
            c.getVeiculo().colocarEmManutencao(); // retira da disponibilidade
        }
        return c;
    }

    public void registrarAvaria(int numeroContrato, String descricao, double valor) throws LocadoraException {
        exigirContrato(numeroContrato).adicionarAvaria(new Avaria(descricao, valor));
    }

    // ---------------- manutenção ----------------
    public List<Veiculo> veiculosParaManutencao(LocalDate hoje) {
        List<Veiculo> r = new ArrayList<>();
        for (Veiculo v : veiculos) {
            if (v.isEmManutencao() || v.precisaRevisao(hoje)) r.add(v);
        }
        return r;
    }

    public void enviarParaManutencao(String placa) throws LocadoraException {
        Veiculo v = exigirVeiculo(placa);
        for (Contrato c : contratos) {
            if (c.getVeiculo() == v && c.getStatus() == StatusContrato.ABERTO) {
                throw new VeiculoIndisponivelException("O veículo " + v.getPlaca()
                        + " está alugado (contrato #" + c.getNumero() + ") e não pode ir para manutenção agora.");
            }
        }
        v.colocarEmManutencao();
    }

    public void concluirRevisao(String placa, LocalDate data, String observacao) throws LocadoraException {
        Veiculo v = exigirVeiculo(placa);
        if (data == null) {
            throw new DadosInvalidosException("Informe a data da revisão.");
        }
        v.registrarRevisao(data);
        revisoes.add(new Revisao(v.getPlaca(), data, v.getQuilometragem(), observacao));
    }

    // ---------------- relatório ----------------
    public RelatorioFaturamento relatorioFaturamento(LocalDate inicio, LocalDate fim) throws DadosInvalidosException {
        return new RelatorioFaturamento(contratos, inicio, fim);
    }

    // ---------------- auxiliares ----------------
    private Contrato contratoConflitante(Veiculo v, LocalDate inicio, LocalDate fim) {
        for (Contrato c : contratos) {
            if (c.getVeiculo() == v && c.sobrepoe(inicio, fim)) return c;
        }
        return null;
    }

    private int contarEncerrados(Cliente cli) {
        int n = 0;
        for (Contrato c : contratos) {
            if (c.getCliente() == cli && c.getStatus() == StatusContrato.ENCERRADO) n++;
        }
        return n;
    }

    private Veiculo exigirVeiculo(String placa) throws DadosInvalidosException {
        Veiculo v = buscarVeiculo(placa);
        if (v == null) throw new DadosInvalidosException("Veículo não encontrado (placa: " + placa + ").");
        return v;
    }

    private Cliente exigirCliente(String documento) throws DadosInvalidosException {
        Cliente c = buscarCliente(documento);
        if (c == null) throw new DadosInvalidosException("Cliente não encontrado (documento: " + documento + ").");
        return c;
    }

    private Contrato exigirContrato(int numero) throws DadosInvalidosException {
        for (Contrato c : contratos) {
            if (c.getNumero() == numero) return c;
        }
        throw new DadosInvalidosException("Contrato #" + numero + " não encontrado.");
    }

    public List<Veiculo> getVeiculos() { return Collections.unmodifiableList(veiculos); }
    public List<Cliente> getClientes() { return Collections.unmodifiableList(clientes); }
    public List<Contrato> getContratos() { return Collections.unmodifiableList(contratos); }
    public List<Revisao> getRevisoes() { return Collections.unmodifiableList(revisoes); }
}
