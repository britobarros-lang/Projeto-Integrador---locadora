package locadora.excecoes;

/** Exceção base do sistema: todas as falhas de regra de negócio herdam dela. */
public class LocadoraException extends Exception {
    private static final long serialVersionUID = 1L;

    public LocadoraException(String mensagem) {
        super(mensagem);
    }

    public LocadoraException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
