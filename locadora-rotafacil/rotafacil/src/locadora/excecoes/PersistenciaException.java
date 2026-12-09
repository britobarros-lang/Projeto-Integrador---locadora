package locadora.excecoes;

/** Falha ao ler ou gravar os dados em disco. */
public class PersistenciaException extends LocadoraException {
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
