package locadora.modelo;

/** Categorias de CNH usadas pela locadora (inclui as combinadas AB e AD). */
public enum Habilitacao {
    A, B, C, D, AB, AD;

    /** Indica se esta categoria de CNH permite conduzir um veículo que exige a categoria informada. */
    public boolean cobre(Habilitacao exigida) {
        switch (this) {
            case A:  return exigida == A;
            case B:  return exigida == B;
            case C:  return exigida == B || exigida == C;
            case D:  return exigida == B || exigida == C || exigida == D;
            case AB: return exigida == A || exigida == B;
            default: return exigida != AB && exigida != AD; // AD cobre A, B, C e D
        }
    }
}
