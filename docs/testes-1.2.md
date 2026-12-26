# Verificação do PFC 1.2

A versão 1.2 incorpora as funções da 1.1. A bateria usa as bibliotecas do PFC, Java 8 e Tomcat 8.5, com MySQL 5.7 e Mailpit separados da demonstração. O Chrome acessa a aplicação pelo Playwright.

## Testes de integração

A [suíte de integração](../test/integracao.cjs) executa cenários com usuários fictícios. O ambiente de teste usa tabelas em memória e remove os próprios contêineres ao final.

| Cenário | Comportamento verificado |
| --- | --- |
| `perfil` | Exige a senha atual, confirma a nova senha, altera os dados e encerra a sessão antiga. A mensagem de boas-vindas não contém senha. |
| `recuperacao` | E-mail divergente, expiração, substituição e uso único do link. Validação do novo acesso. |
| `transferencia` | Cadastro da segunda conta, valor inválido, reenvio e exclusão dos dois lados. Uma transferência de R$ 100,10 mantém o total de R$ 1.050,00 e não vira receita ou despesa. |
| `series` | Recorrência mensal, parcelamento, fim do mês, ano bissexto, reenvio e edição individual. A soma de 3,34, 3,33 e 3,33 é 10,00. |
| `filtros` | Período, categoria, parte da descrição, mínimo, máximo, datas invertidas, combinações vazias e saldo das linhas ocultas. |
| `agenda` | Totais a pagar e receber, dia, mês, pendências de outro mês, projeção, baixa com data inválida, quitação e reabertura. |
| `orcamento` | Criação, alteração e remoção do limite. Utilização abaixo, no limite e acima de 100%. Separação por mês e conta. |
| `exportacoes` | Extrato, categorias e pendências em PDF e XLS. Leitura de texto e totais dos PDFs, assinatura e conteúdo dos arquivos XLS. |
| `entre abas` | Troca da conta ativa em outra aba durante uma transferência ou alteração de orçamento. |
| `migracao` | Atualização de uma senha anterior ao BCrypt, preservação dos hashes já existentes e saldo após reinício. |
| `sem conta` | Acesso de um usuário antigo sem conta. A Agenda e o Orçamento oferecem o cadastro da primeira conta. |
| `cadastro`, `duplicidade`, `acesso`, `administracao`, `simultaneos` | Cadastro, autenticação, permissões, bloqueios e concorrência. |
| `contas`, `categorias`, `validacao`, `lancamentos`, `limites` | Manutenção de contas, árvore de categorias, valores, datas e saldos. |
| `relatorios`, `isolamento`, `reinicio`, `abas` | Arquivos originais, separação de dados entre usuários, persistência e ações em abas diferentes. |
| `gráficos por categoria, virada do ano e troca de conta`, `resumo de hoje e projeção de lançamentos futuros` | Distribuição por categorias, saldo do período, histórico de seis meses, mês vazio e projeção. |

## Demonstração histórica

A [suíte de dezembro de 2015](../test/demonstracao.cjs) usa outro banco temporário. A demonstração da porta 2015 pode continuar aberta enquanto os testes rodam.

| Cenário | Resultado esperado |
| --- | --- |
| `demo historico` | 748 lançamentos em 24 meses, 48 transferências em pares, 144 limites e R$ 20.229,33 nas três contas. Os dois quadros da tela inicial mostram oito linhas cada. |
| `demo calendario` | Data de 15/12/2015 nas telas financeiras, conta vencida, pagamento futuro recusado, comparação de limites e seis meses no gráfico. |
| `demo baixa` | Ao pagar a internet, o saldo cai de R$ 6.740,60 para R$ 6.651,60 e a projeção fica em R$ 8.271,46. A baixa persiste após reiniciar o Tomcat. Reabrir o lançamento restaura o saldo e a pendência. |
| `demo extrato` | O PDF de dezembro abre com R$ 6.307,58 e fecha com R$ 8.055,40, sem somar as pendências. |

## Testes unitários

O [JUnit 4.6](../test/java/MovimentacaoTest.java) roda durante a construção da imagem. Os testes de cálculo usam valores exatos e datas fixas.

- `distribuiCentavos` compara a soma das parcelas com o total, de duas a 120 parcelas e até R$ 99.999.999,99.
- `mantemDiaOriginal` verifica janeiro, fevereiro e março de 2015 e o início de 2016.
- `recusaParcelaZerada`, `recusaModalidadeInvalida` e `recusaMesForaDoCalendario` cobrem entradas inválidas.
- `ignoraTransferenciaNoResultado` e `recusaMesmaConta` conferem as regras de transferência.
- `limitePorCentavo` testa um centavo abaixo do limite, o valor exato e um centavo acima.

## Como repetir

Siga a seção [Testes do README](../README.md#white_check_mark-testes). Para repetir a compilação com JUnit mesmo se a imagem já estiver em cache, use `docker compose build --no-cache web`. Esse comando recompila a imagem sem iniciar os serviços.

A verificação cobre o ambiente local. O envio de e-mail termina no Mailpit. A bateria não mede desempenho sob carga, compatibilidade com navegadores de 2015 ou segurança para publicação na internet.
