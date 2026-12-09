package locadora.modelo;

/** Contrato para tudo o que gera uma cobrança (contratos e avarias, que não têm relação de herança). */
public interface Cobravel {
    double getValorCobrado();

    String descricaoCobranca();
}
