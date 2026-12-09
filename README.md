# 🚗 RotaFácil — Sistema de Gestão para Locadora de Veículos

O **RotaFácil** é uma aplicação desktop desenvolvida em **Java (Swing)** para automatizar e organizar a rotina operacional de uma locadora de veículos. O sistema controla todo o ciclo de locação em etapas sequenciais e validadas, garantindo que nenhum contrato seja aberto de forma irregular ou com veículos indisponíveis.

---

## 📋 Funcionalidades Principais

O sistema é dividido em **6 módulos integrados**, acessíveis por abas na interface principal:

1. **Veículos (Gestão de Frota)**
   * Cadastro, edição e remoção de veículos por categoria (Passeio, Motos, Caminhonetes, Vans), placa, modelo, ano, quilometragem atual e quilometragem da última revisão.
   * Bloqueio automático de edição para **Categoria** e **Placa** após o cadastro, garantindo a integridade do histórico.
   * Monitoramento contínuo da situação operacional de cada veículo (`Disponível`, `Alugado`, `Em Manutenção`).

2. **Clientes (Cadastro e Validação de CNH)**
   * Registro de clientes **Pessoa Física** ou **Pessoa Jurídica** (Nome/Razão Social, CPF/CNPJ, categoria da CNH e data de validade).
   * Validação automática da vigência da CNH e compatibilidade entre a categoria de habilitação do condutor e o veículo desejado.

3. **Locação (Abertura de Contratos)**
   * Consulta de disponibilidade por período (`Retirada` e `Devolução prevista`) e categoria, exibindo o valor da diária e a habilitação exigida.
   * Formalização do contrato vinculando cliente habilitado e veículo disponível, com registro do nível de combustível na retirada (`%`) e opção de contratação de seguro.

4. **Devolução (Vistoria e Encerramento)**
   * Conferência de retorno com registro de data de entrega, quilometragem final e nível de combustível.
   * Lançamento de eventuais **avarias** (descrição e valor) durante a vigência ou no fechamento do contrato.
   * Cálculo automático de encargos extras (atrasos, km excedente, combustível e avarias) e atualização imediata do status do veículo.

5. **Manutenção (Revisões Preventivas)**
   * Controle de veículos que atingiram o limite de quilometragem para revisão ou foram encaminhados para reparo.
   * Registro de conclusão de manutenção com data e observações técnicas, alimentando um **histórico permanente de revisões concluídas**.

6. **Relatórios (Faturamento)**
   * Geração de relatórios financeiros consolidados por período (`De` / `Até`), permitindo acompanhar o faturamento total das locações encerradas.

---

## 🔄 Fluxo Operacional

```text
[Cadastro de Veículos] ──┐
                         ├──► [Abertura de Locação] ──► [Devolução & Vistoria] ──► [Relatórios]
[Cadastro de Clientes] ──┘                                       │
                                                                 ▼
                                                     [Manutenção / Revisão]
