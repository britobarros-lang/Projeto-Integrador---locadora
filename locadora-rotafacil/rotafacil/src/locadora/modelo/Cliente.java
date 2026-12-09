package locadora.modelo;

import java.io.Serializable;
import java.time.LocalDate;

import locadora.excecoes.DadosInvalidosException;

/** Abstração de um cliente (pessoa física ou jurídica) e de seu condutor habilitado. */
public abstract class Cliente implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private String documento;
    private Habilitacao habilitacao;
    private LocalDate validadeHabilitacao;

    protected Cliente(String nome, String documento, Habilitacao habilitacao, LocalDate validadeHabilitacao)
            throws DadosInvalidosException {
        setNome(nome);
        setDocumento(documento);
        setHabilitacao(habilitacao);
        setValidadeHabilitacao(validadeHabilitacao);
    }

    // ---- regras que variam por tipo de cliente (polimorfismo) ----
    public abstract String tipo();

    /** Quantidade de dígitos do documento (11 para CPF, 14 para CNPJ). */
    protected abstract int digitosDocumento();

    public abstract double percentualDesconto(int contratosEncerrados);

    public abstract LocalDate vencimentoPagamento(LocalDate retirada, LocalDate devolucao);

    public abstract String condicaoPagamento();

    // ---- encapsulamento ----
    public void setNome(String nome) throws DadosInvalidosException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadosInvalidosException("O nome do cliente é obrigatório.");
        }
        this.nome = nome.trim();
    }

    private void setDocumento(String documento) throws DadosInvalidosException {
        if (documento == null || documento.trim().isEmpty()) {
            throw new DadosInvalidosException("O documento (CPF/CNPJ) é obrigatório.");
        }
        String digitos = documento.replaceAll("[^0-9]", "");
        if (digitos.length() != digitosDocumento()) {
            throw new DadosInvalidosException("Documento inválido: informe " + digitosDocumento()
                    + " dígitos (" + (digitosDocumento() == 11 ? "CPF" : "CNPJ") + ").");
        }
        this.documento = digitos;
    }

    public void setHabilitacao(Habilitacao habilitacao) throws DadosInvalidosException {
        if (habilitacao == null) {
            throw new DadosInvalidosException("Informe a categoria da habilitação.");
        }
        this.habilitacao = habilitacao;
    }

    public void setValidadeHabilitacao(LocalDate validade) throws DadosInvalidosException {
        if (validade == null) {
            throw new DadosInvalidosException("Informe a validade da habilitação.");
        }
        this.validadeHabilitacao = validade;
    }

    public String getNome() { return nome; }
    public String getDocumento() { return documento; }
    public Habilitacao getHabilitacao() { return habilitacao; }
    public LocalDate getValidadeHabilitacao() { return validadeHabilitacao; }

    @Override
    public String toString() {
        return nome + " (" + tipo() + ")";
    }
}
