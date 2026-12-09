package locadora.persistencia;

import locadora.excecoes.PersistenciaException;
import locadora.modelo.Locadora;

/** Contrato de persistência: a aplicação não sabe se os dados vão para arquivo, banco etc. */
public interface Repositorio {
    Locadora carregar() throws PersistenciaException;

    void salvar(Locadora locadora) throws PersistenciaException;
}
