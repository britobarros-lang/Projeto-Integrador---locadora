package locadora.modelo;

import java.time.LocalDate;

import locadora.excecoes.DadosInvalidosException;

/** Motocicleta: seguro de 25% da diária por dia (maior risco). */
public class Moto extends Veiculo {
    private static final long serialVersionUID = 1L;

    public Moto(String placa, String modelo, int ano, int quilometragem, int kmUltimaRevisao,
                 LocalDate dataUltimaRevisao)
            throws DadosInvalidosException {
        super(placa, modelo, ano, quilometragem, kmUltimaRevisao, dataUltimaRevisao);
    }

    @Override
    public String categoria() {
        return "Moto";
    }

    @Override
    public double valorDiaria() {
        return 80.0;
    }

    @Override
    public double valorSeguro(int dias) {
        return valorDiaria() * dias * 0.25;
    }

    @Override
    public Habilitacao habilitacaoExigida() {
        return Habilitacao.A;
    }

    @Override
    public int intervaloRevisaoKm() {
        return 3000;
    }

    @Override
    public double capacidadeTanqueLitros() {
        return 15.0;
    }
}
