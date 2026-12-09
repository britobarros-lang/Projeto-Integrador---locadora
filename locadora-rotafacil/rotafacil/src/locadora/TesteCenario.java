package locadora;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import locadora.excecoes.LocadoraException;
import locadora.modelo.*;
import locadora.persistencia.RepositorioArquivo;

/** Roda o cenário de demonstração do enunciado sem interface gráfica (console). */
public class TesteCenario {
    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempFile("locadora", ".dat");
        Files.delete(tmp);
        RepositorioArquivo repo = new RepositorioArquivo(tmp);
        Locadora l = new Locadora();
        LocalDate hoje = LocalDate.now();

        // a) cadastros
        l.cadastrarVeiculo(new Carro("ABC1D23", "Fiat Argo", 2023, 12000, 12000, hoje));
        l.cadastrarVeiculo(new Caminhonete("DEF2E34", "Hilux", 2022, 30000, 30000, hoje));
        l.cadastrarVeiculo(new Van("GHI3F45", "Sprinter", 2021, 50000, 50000, hoje));
        l.cadastrarVeiculo(new Moto("JKL4G56", "CG 160", 2024, 2800, 0, hoje));
        l.cadastrarCliente(new PessoaFisica("Maria Silva", "123.456.789-01", Habilitacao.AB, hoje.plusYears(3)));
        l.cadastrarCliente(new PessoaJuridica("Transportes Grajaú", "12.345.678/0001-90", Habilitacao.AD, hoje.plusYears(2)));

        l.cadastrarCliente(new PessoaFisica("João Souza", "987.654.321-00", Habilitacao.B, hoje.plusYears(1)));

        // b) dois contratos de categorias diferentes
        Contrato c1 = l.abrirContrato("ABC1D23", "12345678901", hoje.minusDays(3), hoje.minusDays(1), true, 100);
        Contrato c2 = l.abrirContrato("JKL4G56", "12345678000190", hoje, hoje.plusDays(2), true, 100);
        System.out.println(c1.resumo() + "\n");
        System.out.println(c2.resumo() + "\n");

        // c) erros tratados
        l.enviarParaManutencao("GHI3F45");
        tentar(() -> l.abrirContrato("GHI3F45", "12345678000190", hoje, hoje.plusDays(1), false, 100));
        tentar(() -> l.abrirContrato("DEF2E34", "98765432100", hoje, hoje.plusDays(1), false, 100)); // CNH B x C
        tentar(() -> l.abrirContrato("ABC1D23", "12345678901", hoje.minusDays(2), hoje, false, 100)); // sobreposto? (c1 já aberto)
        tentar(() -> l.registrarDevolucao(c1.getNumero(), hoje, 10, 50));   // km menor
        tentar(() -> l.registrarDevolucao(c1.getNumero(), hoje.minusDays(9), 12500, 50)); // data invertida
        tentar(() -> l.removerVeiculo("ABC1D23"));                            // contrato aberto

        // d) devolução com atraso e combustível faltando
        Contrato d = l.registrarDevolucao(c1.getNumero(), hoje, 12500, 40);
        System.out.println(d.resumo() + "\n");

        // e) moto atinge km de revisão -> sai da disponibilidade
        l.registrarDevolucao(c2.getNumero(), hoje.plusDays(2), 3100, 100);
        System.out.println("Moto em manutenção? " + l.buscarVeiculo("JKL4G56").isEmManutencao());
        System.out.println("Disponíveis hoje: " + l.disponiveis(hoje.plusDays(5), hoje.plusDays(6), null));

        // f) persistência
        repo.salvar(l);
        Locadora l2 = repo.carregar();
        System.out.println("Após reabrir: " + l2.getVeiculos().size() + " veículos, " + l2.getClientes().size()
                + " clientes, " + l2.getContratos().size() + " contratos");
        System.out.println(l2.relatorioFaturamento(hoje.minusDays(5), hoje.plusDays(5)).texto());
        Files.deleteIfExists(tmp);
    }

    private interface Acao { void run() throws LocadoraException; }

    private static void tentar(Acao a) {
        try {
            a.run();
            System.out.println("!! esperava erro e nada aconteceu");
        } catch (LocadoraException e) {
            System.out.println("[" + e.getClass().getSimpleName() + "] " + e.getMessage());
        }
    }
}
