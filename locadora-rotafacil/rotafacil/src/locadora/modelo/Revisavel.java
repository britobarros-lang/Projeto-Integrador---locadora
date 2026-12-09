package locadora.modelo;

import java.time.LocalDate;

/** Contrato para quem passa por revisões periódicas (por quilometragem ou por tempo). */
public interface Revisavel {
    boolean precisaRevisao(LocalDate hoje);

    String motivoRevisao(LocalDate hoje);

    void registrarRevisao(LocalDate data);
}
