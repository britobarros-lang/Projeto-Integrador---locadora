package locadora.modelo;

import java.time.LocalDate;

import locadora.excecoes.DadosInvalidosException;

/** Carro de passeio: seguro de 10% da diária por dia. */
public class Carro extends Veiculo {
    private static final long serialVersionUID = 1L;

    public Carro(String placa, String modelo, int ano, int quilometragem, int kmUltimaRevisao,
                 LocalDate dataUltimaRevisao)
            throws DadosInvalidosException {
        super(placa, modelo, ano, quilometragem, kmUltimaRevisao, dataUltimaRevisao);
    }

    @Override
    public String categoria() {
        return "Passeio";
    }

    @Override
    public double valorDiaria() {
        return 150.0;
    }

    @Override
    public double valorSeguro(int dias) {
        return valorDiaria() * dias * 0.10;
    }

    @Override
    public Habilitacao habilitacaoExigida() {
        return Habilitacao.B;
    }

    @Override
    public int intervaloRevisaoKm() {
        return 10000;
    }

    @Override
    public double capacidadeTanqueLitros() {
        return 50.0;
    }
}
