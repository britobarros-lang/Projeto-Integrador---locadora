package locadora.excecoes;

/** Tentativa de remover veículo ou cliente que ainda possui contrato aberto. */
public class RegistroEmUsoException extends LocadoraException {
    private static final long serialVersionUID = 1L;

    public RegistroEmUsoException(String mensagem) {
        super(mensagem);
    }

    public RegistroEmUsoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
