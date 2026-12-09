package locadora.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import locadora.excecoes.DadosInvalidosException;

/** Faturamento dos contratos encerrados em um período, agrupado por categoria de veículo. */
public class RelatorioFaturamento {
    private final LocalDate inicio;
    private final LocalDate fim;
    private final Map<String, Double> porCategoria = new TreeMap<>();
    private double total;
    private int quantidadeContratos;

    public RelatorioFaturamento(List<Contrato> contratos, LocalDate inicio, LocalDate fim)
            throws DadosInvalidosException {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new DadosInvalidosException("Período inválido: a data final não pode ser anterior à inicial.");
        }
        this.inicio = inicio;
        this.fim = fim;
        for (Contrato c : contratos) {
            LocalDate d = c.getDevolucaoReal();
            if (c.getStatus() == StatusContrato.ENCERRADO && !d.isBefore(inicio) && !d.isAfter(fim)) {
                porCategoria.merge(c.getVeiculo().categoria(), c.getValorCobrado(), Double::sum);
                total += c.getValorCobrado();
                quantidadeContratos++;
            }
        }
    }

    public Map<String, Double> getPorCategoria() { return Collections.unmodifiableMap(porCategoria); }
    public double getTotal() { return total; }
    public int getQuantidadeContratos() { return quantidadeContratos; }

    public String texto() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Locale br = Locale.forLanguageTag("pt-BR");
        StringBuilder sb = new StringBuilder();
        sb.append("FATURAMENTO de ").append(f.format(inicio)).append(" a ").append(f.format(fim)).append("\n");
        sb.append("Contratos encerrados no período: ").append(quantidadeContratos).append("\n\n");
        if (porCategoria.isEmpty()) {
            sb.append("Nenhum contrato encerrado neste período.\n");
        }
        for (Map.Entry<String, Double> e : porCategoria.entrySet()) {
            sb.append(String.format(br, "%-14s R$ %,12.2f%n", e.getKey(), e.getValue()));
        }
        sb.append("\n").append(String.format(br, "%-14s R$ %,12.2f%n", "TOTAL", total));
        return sb.toString();
    }
}
