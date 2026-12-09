# Quadro-resumo dos 10 itens (Grupo D - Locadora Rota Fácil)

> Linhas conferidas na versão atual do código. **Se vocês editarem os arquivos, reconfiram os números de linha** (ou usem o link do GitHub com `#L..`).

| # | Item | Onde (arquivo:linha) | Por que, no problema da locadora |
|---|------|----------------------|----------------------------------|
| 1 | Abstração | `modelo/Veiculo.java:13`, `modelo/Cliente.java:9`, `modelo/Contrato.java:15` | Só o que importa: placa, km, revisão, CNH, datas e valores. Não modelamos cor, chassi, endereço etc. |
| 2 | Encapsulamento | `modelo/Veiculo.java:17` (atributos privados) e `:102` (setPlaca valida formato); `modelo/Cliente.java` (setDocumento/setNome) | Placa e documento vazios/inválidos são rejeitados dentro da própria classe. |
| 3 | Associação | `modelo/Locadora.java:19-22` (1 : 0..*), `modelo/Contrato.java` (campos veiculo e cliente, 0..* : 1; avarias 1 : 0..*) | Um contrato liga 1 veículo e 1 cliente; veículo/cliente podem ter vários contratos. |
| 4 | Herança | `modelo/Carro.java:8` (e Caminhonete, Van, Moto); `modelo/PessoaFisica.java`, `modelo/PessoaJuridica.java` | Carro **é um** Veículo; PF/PJ **é um** Cliente. |
| 5 | Classes abstratas | `modelo/Veiculo.java:13` (métodos abstratos `:42-52`), `modelo/Cliente.java:9` (`:26-35`) | Não existe "veículo genérico" para alugar: sempre uma categoria concreta. |
| 6 | Polimorfismo | `modelo/Contrato.java:65` (`veiculo.valorSeguro(dias)`), `:137` (`cliente.vencimentoPagamento`), `modelo/Locadora.java:140` (`cli.percentualDesconto`) | Mesma chamada, seguro/diária/desconto diferentes por categoria, **sem `if` por tipo**. |
| 7 | Interfaces | `modelo/Cobravel.java:4` (Contrato e Avaria, `Contrato.java:15`, `Avaria.java:8`); `modelo/Revisavel.java:6` (Veiculo); `persistencia/Repositorio.java` | Contrato e Avaria não têm herança em comum, mas ambos geram cobrança. |
| 8 | Exceções | `excecoes/*.java`; lançadas em `modelo/Locadora.java:53, 89, 120-137, 174`; tratadas em `gui/PainelBase.java` (método `executar`) | Usuário vê "Veículo em manutenção...", nunca stack trace. |
| 9 | Persistência | `persistencia/RepositorioArquivo.java:27` (carregar) e `:41` (salvar); chamada em cada tela via `salvar()` | Frota, clientes, contratos, avarias e revisões sobrevivem ao fechar o sistema. |
| 10 | Interface gráfica | `gui/JanelaPrincipal.java:15` e `gui/Painel*.java` | Abas por papel (atendente, frota, diretoria); sem regra de negócio nas telas. |
