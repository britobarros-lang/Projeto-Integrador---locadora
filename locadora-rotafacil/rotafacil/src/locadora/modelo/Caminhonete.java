package locadora.modelo;

import java.time.LocalDate;

import locadora.excecoes.DadosInvalidosException;

/** Caminhonete: seguro de 15% da diária por dia + taxa fixa de R$ 60 (carga). */
public class Caminhonete extends Veiculo {
    private static final long serialVersionUID = 1L;

    public Caminhonete(String placa, String modelo, int ano, int quilometragem, int kmUltimaRevisao,
                 LocalDate dataUltimaRevisao)
            throws DadosInvalidosException {
        super(placa, modelo, ano, quilometragem, kmUltimaRevisao, dataUltimaRevisao);
    }

    @Override
    public String categoria() {
        return "Caminhonete";
    }

    @Override
    public double valorDiaria() {
        return 250.0;
    }

    @Override
    public double valorSeguro(int dias) {
        return valorDiaria() * dias * 0.15 + 60.0;
    }

    @Override
    public Habilitacao habilitacaoExigida() {
        return Habilitacao.C;
    }

    @Override
    public int intervaloRevisaoKm() {
        return 10000;
    }

    @Override
    public double capacidadeTanqueLitros() {
        return 80.0;
    }
}
