package locadora.excecoes;

/** Dados obrigatórios vazios, em formato inválido, datas invertidas, km incoerente etc. */
public class DadosInvalidosException extends LocadoraException {
    private static final long serialVersionUID = 1L;

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }

    public DadosInvalidosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
