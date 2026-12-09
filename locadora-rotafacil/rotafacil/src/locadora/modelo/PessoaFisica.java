package locadora.modelo;

import java.time.LocalDate;

import locadora.excecoes.DadosInvalidosException;

/** Pessoa física: sem desconto e paga na retirada. */
public class PessoaFisica extends Cliente {
    private static final long serialVersionUID = 1L;

    public PessoaFisica(String nome, String cpf, Habilitacao habilitacao, LocalDate validadeHabilitacao)
            throws DadosInvalidosException {
        super(nome, cpf, habilitacao, validadeHabilitacao);
    }

    @Override
    public String tipo() {
        return "Pessoa Física";
    }

    @Override
    protected int digitosDocumento() {
        return 11;
    }

    @Override
    public double percentualDesconto(int contratosEncerrados) {
        return 0.0;
    }

    @Override
    public LocalDate vencimentoPagamento(LocalDate retirada, LocalDate devolucao) {
        return retirada;
    }

    @Override
    public String condicaoPagamento() {
        return "Paga na retirada";
    }
}
