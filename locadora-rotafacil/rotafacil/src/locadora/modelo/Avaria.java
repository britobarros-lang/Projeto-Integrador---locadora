package locadora.modelo;

import java.io.Serializable;

import locadora.excecoes.DadosInvalidosException;

/** Dano registrado em um veículo durante uma locação, cobrado do cliente. */
public class Avaria implements Cobravel, Serializable {
    private static final long serialVersionUID = 1L;

    private final String descricao;
    private final double valor;

    public Avaria(String descricao, double valor) throws DadosInvalidosException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new DadosInvalidosException("Descreva a avaria.");
        }
        if (valor <= 0) {
            throw new DadosInvalidosException("O valor da avaria deve ser maior que zero.");
        }
        this.descricao = descricao.trim();
        this.valor = valor;
    }

    public String getDescricao() { return descricao; }

    @Override
    public double getValorCobrado() {
        return valor;
    }

    @Override
    public String descricaoCobranca() {
        return "Avaria: " + descricao;
    }
}
