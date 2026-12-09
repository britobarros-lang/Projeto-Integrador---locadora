package locadora.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.regex.Pattern;

import locadora.excecoes.DadosInvalidosException;

/**
 * Abstração de um veículo da frota. Não é instanciada diretamente: cada categoria
 * (passeio, caminhonete, van, moto) define sua própria diária, seguro, habilitação e intervalo de revisão.
 */
public abstract class Veiculo implements Revisavel, Serializable {
    private static final long serialVersionUID = 1L;
    private static final Pattern PADRAO_PLACA = Pattern.compile("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$");

    private String placa;
    private String modelo;
    private int ano;
    private int quilometragem;
    private int kmUltimaRevisao;
    private LocalDate dataUltimaRevisao;
    private boolean emManutencao;

    protected Veiculo(String placa, String modelo, int ano, int quilometragem, int kmUltimaRevisao,
                      LocalDate dataUltimaRevisao) throws DadosInvalidosException {
        setPlaca(placa);
        setModelo(modelo);
        setAno(ano);
        setQuilometragem(quilometragem);
        if (dataUltimaRevisao == null) {
            throw new DadosInvalidosException("Informe a data da última revisão.");
        }
        if (kmUltimaRevisao < 0 || kmUltimaRevisao > quilometragem) {
            throw new DadosInvalidosException("A quilometragem da última revisão deve estar entre 0 e a quilometragem atual.");
        }
        this.dataUltimaRevisao = dataUltimaRevisao;
        this.kmUltimaRevisao = kmUltimaRevisao;
    }

    // ---- comportamento que varia por categoria (polimorfismo) ----
    public abstract String categoria();

    public abstract double valorDiaria();

    public abstract double valorSeguro(int dias);

    public abstract Habilitacao habilitacaoExigida();

    public abstract int intervaloRevisaoKm();

    public abstract double capacidadeTanqueLitros();

    /** Intervalo de revisão por tempo (comum a todas as categorias, mas pode ser sobrescrito). */
    public int intervaloRevisaoMeses() {
        return 6;
    }

    // ---- Revisavel ----
    @Override
    public boolean precisaRevisao(LocalDate hoje) {
        return !motivoRevisao(hoje).isEmpty();
    }

    @Override
    public String motivoRevisao(LocalDate hoje) {
        if (quilometragem - kmUltimaRevisao >= intervaloRevisaoKm()) {
            return "quilometragem";
        }
        if (!dataUltimaRevisao.plusMonths(intervaloRevisaoMeses()).isAfter(hoje)) {
            return "prazo";
        }
        return "";
    }

    @Override
    public void registrarRevisao(LocalDate data) {
        this.kmUltimaRevisao = quilometragem;
        this.dataUltimaRevisao = data;
        this.emManutencao = false;
    }

    public boolean isDisponivelParaLocacao(LocalDate data) {
        return !emManutencao && !precisaRevisao(data);
    }

    public String situacao(LocalDate hoje) {
        if (emManutencao) {
            return "Em manutenção";
        }
        if (precisaRevisao(hoje)) {
            return "Revisão pendente (" + motivoRevisao(hoje) + ")";
        }
        return "Disponível";
    }

    public void colocarEmManutencao() {
        this.emManutencao = true;
    }

    // ---- encapsulamento: validação nos setters ----
    private void setPlaca(String placa) throws DadosInvalidosException {
        if (placa == null || placa.trim().isEmpty()) {
            throw new DadosInvalidosException("A placa é obrigatória.");
        }
        String normalizada = placa.trim().toUpperCase().replace("-", "");
        if (!PADRAO_PLACA.matcher(normalizada).matches()) {
            throw new DadosInvalidosException("Placa em formato inválido (exemplo: ABC1D23).");
        }
        this.placa = normalizada;
    }

    public void setModelo(String modelo) throws DadosInvalidosException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new DadosInvalidosException("O modelo do veículo é obrigatório.");
        }
        this.modelo = modelo.trim();
    }

    public void setAno(int ano) throws DadosInvalidosException {
        int limite = LocalDate.now().getYear() + 1;
        if (ano < 1980 || ano > limite) {
            throw new DadosInvalidosException("Ano inválido: informe um valor entre 1980 e " + limite + ".");
        }
        this.ano = ano;
    }

    public void setQuilometragem(int quilometragem) throws DadosInvalidosException {
        if (quilometragem < 0) {
            throw new DadosInvalidosException("A quilometragem não pode ser negativa.");
        }
        this.quilometragem = quilometragem;
    }

    public String getPlaca() { return placa; }
    public String getModelo() { return modelo; }
    public int getAno() { return ano; }
    public int getQuilometragem() { return quilometragem; }
    public int getKmUltimaRevisao() { return kmUltimaRevisao; }
    public LocalDate getDataUltimaRevisao() { return dataUltimaRevisao; }
    public boolean isEmManutencao() { return emManutencao; }

    @Override
    public String toString() {
        return categoria() + " " + placa + " - " + modelo;
    }
}
