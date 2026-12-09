# Locadora de Veículos Rota Fácil

Projeto Integrador de POO - ADS 2026/02 - IFMA Campus Grajaú - **Grupo D**

**Integrantes:** _(preencher)_

## Descrição
Aplicação desktop (Java + Swing) para gerenciar a frota, os clientes e os contratos de locação da Rota Fácil:
cadastro de veículos (passeio, caminhonete, van e moto) e clientes (pessoa física e jurídica), consulta de
disponibilidade, abertura de contrato com seguro opcional, devolução com cálculo de atraso/combustível/avarias,
controle de revisões e relatório de faturamento por período e categoria. Os dados são salvos em disco
(serialização) e sobrevivem ao fechamento do sistema.

## Requisitos
- JDK 17 ou superior (testado com Java 21). Nenhuma biblioteca externa.

## Como executar
Linux/macOS:
```bash
./executar.sh
```
Windows: dê dois cliques em `executar.bat` (ou rode-o no terminal).

Manualmente:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")     # Linux/macOS
java -cp out locadora.Main
```
Os dados ficam em `dados/locadora.dat` (criado automaticamente na primeira gravação).

Para rodar o cenário do enunciado sem interface gráfica (conferência rápida das regras):
```bash
java -cp out locadora.TesteCenario
```

## Estrutura
- `locadora.modelo` - regras de negócio (Veiculo, Cliente, Contrato, Locadora...)
- `locadora.excecoes` - exceções próprias
- `locadora.persistencia` - Repositorio (interface) e RepositorioArquivo (serialização)
- `locadora.gui` - telas Swing (sem regra de negócio)
- `docs/` - UML (Mermaid) e quadro-resumo dos dez itens

## Regras principais
| Categoria | Diária | Seguro | CNH exigida | Revisão |
|---|---|---|---|---|
| Passeio | R$ 150 | 10% da diária por dia | B | 10.000 km |
| Caminhonete | R$ 250 | 15% da diária por dia + R$ 60 | C | 10.000 km |
| Van | R$ 300 | 12% da diária por dia + R$ 90 | D | 8.000 km |
| Moto | R$ 80 | 25% da diária por dia | A | 3.000 km |

- Toda categoria também exige revisão a cada 6 meses.
- PJ: 5% de desconto a partir de 2 contratos encerrados, 7% a partir de 5, 10% a partir de 10; pagamento em 30 dias. PF paga na retirada.
- Atraso: diária adicional com acréscimo de 25%. Combustível faltante: litros faltantes x R$ 7,50.
- CNH: C cobre B e C; D cobre B, C e D; AB cobre A e B; AD cobre todas.

## Print
_(adicionar print da tela aqui antes da entrega)_
