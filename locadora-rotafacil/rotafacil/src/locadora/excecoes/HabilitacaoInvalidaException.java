package locadora.excecoes;

/** Habilitação incompatível com a categoria do veículo ou vencida. */
public class HabilitacaoInvalidaException extends LocadoraException {
    private static final long serialVersionUID = 1L;

    public HabilitacaoInvalidaException(String mensagem) {
        super(mensagem);
    }

    public HabilitacaoInvalidaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
