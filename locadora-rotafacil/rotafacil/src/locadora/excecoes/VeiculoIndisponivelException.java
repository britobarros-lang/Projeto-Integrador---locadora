package locadora.excecoes;

/** Veículo indisponível (em manutenção, alugado no período ou inexistente). */
public class VeiculoIndisponivelException extends LocadoraException {
    private static final long serialVersionUID = 1L;

    public VeiculoIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public VeiculoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
