package locadora.modelo;

import java.io.Serializable;
import java.time.LocalDate;

/** Registro histórico de uma revisão concluída. */
public class Revisao implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String placa;
    private final LocalDate data;
    private final int quilometragem;
    private final String observacao;

    public Revisao(String placa, LocalDate data, int quilometragem, String observacao) {
        this.placa = placa;
        this.data = data;
        this.quilometragem = quilometragem;
        this.observacao = observacao == null ? "" : observacao.trim();
    }

    public String getPlaca() { return placa; }
    public LocalDate getData() { return data; }
    public int getQuilometragem() { return quilometragem; }
    public String getObservacao() { return observacao; }
}
