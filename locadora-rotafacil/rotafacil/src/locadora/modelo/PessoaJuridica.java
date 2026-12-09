package locadora.modelo;

import java.time.LocalDate;

import locadora.excecoes.DadosInvalidosException;

/** Pessoa jurídica: desconto por volume de contratos e pagamento em 30 dias após a devolução. */
public class PessoaJuridica extends Cliente {
    private static final long serialVersionUID = 1L;
    public static final int PRAZO_PAGAMENTO_DIAS = 30;

    public PessoaJuridica(String razaoSocial, String cnpj, Habilitacao habilitacaoCondutor, LocalDate validadeHabilitacao)
            throws DadosInvalidosException {
        super(razaoSocial, cnpj, habilitacaoCondutor, validadeHabilitacao);
    }

    @Override
    public String tipo() {
        return "Pessoa Jurídica";
    }

    @Override
    protected int digitosDocumento() {
        return 14;
    }

    /** 5% a partir de 2 contratos encerrados, 7% a partir de 5 e 10% a partir de 10. */
    @Override
    public double percentualDesconto(int contratosEncerrados) {
        if (contratosEncerrados >= 10) return 10.0;
        if (contratosEncerrados >= 5) return 7.0;
        if (contratosEncerrados >= 2) return 5.0;
        return 0.0;
    }

    @Override
    public LocalDate vencimentoPagamento(LocalDate retirada, LocalDate devolucao) {
        return devolucao.plusDays(PRAZO_PAGAMENTO_DIAS);
    }

    @Override
    public String condicaoPagamento() {
        return "Faturado em " + PRAZO_PAGAMENTO_DIAS + " dias";
    }
}
