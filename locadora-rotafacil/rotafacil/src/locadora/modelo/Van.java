package locadora.modelo;

import java.time.LocalDate;

import locadora.excecoes.DadosInvalidosException;

/** Van: seguro de 12% da diária por dia + taxa fixa de R$ 90 (passageiros). */
public class Van extends Veiculo {
    private static final long serialVersionUID = 1L;

    public Van(String placa, String modelo, int ano, int quilometragem, int kmUltimaRevisao,
                 LocalDate dataUltimaRevisao)
            throws DadosInvalidosException {
        super(placa, modelo, ano, quilometragem, kmUltimaRevisao, dataUltimaRevisao);
    }

    @Override
    public String categoria() {
        return "Van";
    }

    @Override
    public double valorDiaria() {
        return 300.0;
    }

    @Override
    public double valorSeguro(int dias) {
        return valorDiaria() * dias * 0.12 + 90.0;
    }

    @Override
    public Habilitacao habilitacaoExigida() {
        return Habilitacao.D;
    }

    @Override
    public int intervaloRevisaoKm() {
        return 8000;
    }

    @Override
    public double capacidadeTanqueLitros() {
        return 70.0;
    }
}
