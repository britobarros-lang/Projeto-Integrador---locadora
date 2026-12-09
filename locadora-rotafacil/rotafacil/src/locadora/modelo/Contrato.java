package locadora.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import locadora.excecoes.DadosInvalidosException;

/** Contrato de locação: da retirada à devolução, com cálculo de diárias, seguro, atraso, combustível e avarias. */
public class Contrato implements Cobravel, Serializable {
    private static final long serialVersionUID = 1L;
    public static final double ACRESCIMO_ATRASO = 1.25;
    public static final double PRECO_COMBUSTIVEL_LITRO = 7.50;
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final int numero;
    private final Veiculo veiculo;
    private final Cliente cliente;
    private final LocalDate retirada;
    private final LocalDate devolucaoPrevista;
    private final boolean seguroContratado;
    private final int kmRetirada;
    private final double combustivelRetirada; // % do tanque
    private final double diariaAplicada;
    private final double percentualDesconto;
    private final double valorDiarias;
    private final double valorSeguro;
    private final double valorDesconto;

    private StatusContrato status = StatusContrato.ABERTO;
    private LocalDate devolucaoReal;
    private int kmDevolucao;
    private double combustivelDevolucao;
    private double valorAtraso;
    private double valorCombustivel;
    private final List<Avaria> avarias = new ArrayList<>();

    public Contrato(int numero, Veiculo veiculo, Cliente cliente, LocalDate retirada, LocalDate devolucaoPrevista,
                    boolean seguroContratado, double combustivelRetirada, double percentualDesconto)
            throws DadosInvalidosException {
        if (retirada == null || devolucaoPrevista == null) {
            throw new DadosInvalidosException("Informe as datas de retirada e de devolução prevista.");
        }
        if (!devolucaoPrevista.isAfter(retirada)) {
            throw new DadosInvalidosException("A devolução prevista deve ser posterior à data de retirada.");
        }
        validarCombustivel(combustivelRetirada);
        this.numero = numero;
        this.veiculo = veiculo;
        this.cliente = cliente;
        this.retirada = retirada;
        this.devolucaoPrevista = devolucaoPrevista;
        this.seguroContratado = seguroContratado;
        this.kmRetirada = veiculo.getQuilometragem();
        this.combustivelRetirada = combustivelRetirada;
        this.percentualDesconto = percentualDesconto;
        this.diariaAplicada = veiculo.valorDiaria();
        int dias = diasPrevistos();
        this.valorDiarias = diariaAplicada * dias;
        this.valorSeguro = seguroContratado ? veiculo.valorSeguro(dias) : 0.0;
        this.valorDesconto = valorDiarias * percentualDesconto / 100.0;
    }

    private static void validarCombustivel(double c) throws DadosInvalidosException {
        if (c < 0 || c > 100) {
            throw new DadosInvalidosException("O nível de combustível deve estar entre 0 e 100%.");
        }
    }

    public int diasPrevistos() {
        return (int) ChronoUnit.DAYS.between(retirada, devolucaoPrevista);
    }

    public int getDiasAtraso() {
        if (devolucaoReal == null) {
            return 0;
        }
        return (int) Math.max(0, ChronoUnit.DAYS.between(devolucaoPrevista, devolucaoReal));
    }

    /** Registra a devolução e calcula atraso e combustível faltante. */
    public void encerrar(LocalDate real, int km, double combustivel) throws DadosInvalidosException {
        if (status == StatusContrato.ENCERRADO) {
            throw new DadosInvalidosException("Este contrato já foi encerrado.");
        }
        if (real == null) {
            throw new DadosInvalidosException("Informe a data de devolução.");
        }
        if (real.isBefore(retirada)) {
            throw new DadosInvalidosException("A data de devolução não pode ser anterior à data de retirada.");
        }
        if (km < kmRetirada) {
            throw new DadosInvalidosException("A quilometragem de devolução (" + km
                    + ") não pode ser menor que a da retirada (" + kmRetirada + ").");
        }
        validarCombustivel(combustivel);

        this.devolucaoReal = real;
        this.kmDevolucao = km;
        this.combustivelDevolucao = combustivel;
        this.valorAtraso = getDiasAtraso() * diariaAplicada * ACRESCIMO_ATRASO;
        if (combustivel < combustivelRetirada) {
            double litros = (combustivelRetirada - combustivel) / 100.0 * veiculo.capacidadeTanqueLitros();
            this.valorCombustivel = litros * PRECO_COMBUSTIVEL_LITRO;
        }
        veiculo.setQuilometragem(km);
        this.status = StatusContrato.ENCERRADO;
    }

    public void adicionarAvaria(Avaria avaria) {
        avarias.add(avaria);
    }

    public double getValorAvarias() {
        double total = 0;
        for (Avaria a : avarias) {
            total += a.getValorCobrado();
        }
        return total;
    }

    /** Fim do período ocupado: a devolução real, se já houve, ou a prevista. */
    public LocalDate fimEfetivo() {
        return status == StatusContrato.ENCERRADO ? devolucaoReal : devolucaoPrevista;
    }

    public boolean sobrepoe(LocalDate inicio, LocalDate fim) {
        return inicio.isBefore(fimEfetivo()) && retirada.isBefore(fim);
    }

    public LocalDate vencimento() {
        return cliente.vencimentoPagamento(retirada, devolucaoReal != null ? devolucaoReal : devolucaoPrevista);
    }

    @Override
    public double getValorCobrado() {
        return valorDiarias - valorDesconto + valorSeguro + valorAtraso + valorCombustivel + getValorAvarias();
    }

    @Override
    public String descricaoCobranca() {
        return "Contrato #" + numero + " - " + veiculo.getPlaca();
    }

    public String resumo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Contrato #").append(numero).append(" - ").append(veiculo).append('\n');
        sb.append("Cliente: ").append(cliente).append(" - ").append(cliente.condicaoPagamento()).append('\n');
        sb.append("Período: ").append(DATA.format(retirada)).append(" a ").append(DATA.format(devolucaoPrevista))
          .append(" (").append(diasPrevistos()).append(" diária(s) de ").append(brl(diariaAplicada)).append(")\n");
        sb.append("Diárias: ").append(brl(valorDiarias)).append('\n');
        if (valorDesconto > 0) {
            sb.append("Desconto (").append(percentualDesconto).append("%): - ").append(brl(valorDesconto)).append('\n');
        }
        sb.append("Seguro: ").append(seguroContratado ? brl(valorSeguro) : "não contratado").append('\n');
        if (status == StatusContrato.ENCERRADO) {
            sb.append("Devolução em ").append(DATA.format(devolucaoReal)).append(" com ").append(kmDevolucao).append(" km\n");
            if (getDiasAtraso() > 0) {
                sb.append("Atraso (").append(getDiasAtraso()).append(" dia(s), acréscimo de 25%): ")
                  .append(brl(valorAtraso)).append('\n');
            }
            if (valorCombustivel > 0) {
                sb.append("Combustível faltante (retirada ").append((int) combustivelRetirada).append("%, devolução ")
                  .append((int) combustivelDevolucao).append("%): ").append(brl(valorCombustivel)).append('\n');
            }
        }
        if (!avarias.isEmpty()) {
            sb.append("Avarias: ").append(brl(getValorAvarias())).append('\n');
        }
        sb.append(status == StatusContrato.ENCERRADO ? "TOTAL: " : "TOTAL PREVISTO: ").append(brl(getValorCobrado())).append('\n');
        sb.append("Vencimento: ").append(DATA.format(vencimento()));
        return sb.toString();
    }

    private static String brl(double v) {
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", v);
    }

    public int getNumero() { return numero; }
    public Veiculo getVeiculo() { return veiculo; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getRetirada() { return retirada; }
    public LocalDate getDevolucaoPrevista() { return devolucaoPrevista; }
    public LocalDate getDevolucaoReal() { return devolucaoReal; }
    public boolean isSeguroContratado() { return seguroContratado; }
    public int getKmRetirada() { return kmRetirada; }
    public StatusContrato getStatus() { return status; }
    public List<Avaria> getAvarias() { return Collections.unmodifiableList(avarias); }
}
