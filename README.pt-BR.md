# PFC — Personal Financial Control

![Java 8](https://img.shields.io/badge/Java%208-57606A?style=flat)
![JSF 2](https://img.shields.io/badge/JSF%202-57606A?style=flat)
![PrimeFaces 3](https://img.shields.io/badge/PrimeFaces%203-57606A?style=flat)
![Hibernate 3.5](https://img.shields.io/badge/Hibernate%203.5-57606A?style=flat)
![Tomcat 8.5](https://img.shields.io/badge/Tomcat%208.5-57606A?style=flat)
![MySQL 5.7](https://img.shields.io/badge/MySQL%205.7-57606A?style=flat)
![Docker Compose](https://img.shields.io/badge/Docker%20Compose-57606A?style=flat)

A ideia do PFC era abrir a conta corrente e ver quanto ainda dava para gastar até o próximo salário. Cada conta tem seu extrato. Dá para separar os gastos por categoria, conferir o que vence nos próximos dias e imprimir o movimento do mês.

[Como começar](#como-começar) · [Dezembro de 2015](#dezembro-de-2015) · [Galeria](#galeria) · [Tecnologias](#tecnologias) · [Testes](#testes) · [TCC e artigo](#documentos) · [English](README.md)

![Conta corrente da Marina em 15 de dezembro de 2015, com o resumo do mês e os próximos lançamentos](docs/telas/principal.png)

<a id="rocket-como-executar"></a>

## Como começar

> **Use o PFC apenas no seu computador, com dados fictícios e uma senha descartável.** O projeto conserva bibliotecas antigas. O Compose limita o acesso à máquina local e o Mailpit recebe os e-mails de teste.
>
> Se você já tem uma base da versão 1.0, [faça uma cópia antes de atualizar](docs/guia.md#atualizar-uma-base-da-versão-10). A versão original não reconhece as senhas após a migração.

Use Git e Docker com o plugin Compose. A primeira montagem precisa de internet para baixar as imagens e as bibliotecas. Na pasta onde quer guardar o projeto, execute

```sh
git clone https://github.com/ddcsilva/Personal-Financial-Control.git personal-financial-control
cd personal-financial-control
docker compose --env-file demo.env up -d --build
```

Aguarde o MySQL e o Tomcat iniciarem e abra **[a demonstração na porta 2015](http://127.0.0.1:2015/PFC/)**.

| Login | Senha | Data de referência |
| --- | --- | --- |
| `marina` | `pfc2015` | 15/12/2015 |

O histórico é criado na primeira inicialização com o banco vazio. As alterações ficam salvas. Para parar a demonstração, use `docker compose --env-file demo.env stop`. Para retomá-la, use `docker compose --env-file demo.env up -d`.

### Começar com uma conta nova

Execute `docker compose up -d --build`, abra [o PFC na porta 2014](http://localhost:2014/PFC/) e clique em **Registre-se**. Essa instalação usa a data atual e tem seu próprio banco de dados. Você pode manter as duas abertas. Para parar apenas a instalação comum, use `docker compose stop`.

O [guia de uso](docs/guia.md) explica como lançar uma compra em parcelas, imprimir um extrato, recuperar a senha pelo Mailpit e atualizar uma base antiga.

<a id="calendar-dezembro-de-2015"></a>

## Dezembro de 2015

Na demonstração, é terça-feira, **15 de dezembro de 2015**. Marina já pagou a última parcela do notebook, foi ao cinema no CenterVale e ainda tem a segunda parte do 13º para receber. A conta de internet venceu no sábado.

1. Entre como `marina` e confira o saldo de **R$ 6.740,60** na conta corrente.
2. Abra **Agenda**, selecione o dia **12** e clique em **Pagar** na linha **Internet**. Mantenha a data de baixa em 15/12. Os R$ 89,00 saem da conta e o saldo passa para **R$ 6.651,60**.
3. Em **Gráficos**, marque **Incluir lançamentos futuros** e clique em **Consultar**. A projeção para o fim do mês continua em **R$ 8.271,46**. Ela já levava em conta a despesa em atraso.
4. Para desfazer o pagamento, volte ao dia 12 na **Agenda** e clique em **Reabrir**.

O [histórico da Marina](src/br/edu/etep/pfc/util/Demonstracao.java) cobre janeiro de 2014 a dezembro de 2015. São 748 lançamentos na conta corrente, na poupança e na carteira, incluindo as duas pontas de 48 transferências. Há também 144 limites mensais por categoria.

<a id="camera-galeria"></a>

## Galeria

Abra cada item para ver a tela com os dados da Marina.

<details>
<summary>Acesso</summary>

![Dados de acesso da demonstração na tela de login](docs/telas/login.png)

</details>

<details>
<summary>Saldos das três contas</summary>

![Saldo inicial e atual de cada conta e total consolidado](docs/telas/conta.png)

</details>

<details>
<summary>Lançamentos e extrato</summary>

![Cadastro de lançamento e extrato com saldo por movimento](docs/telas/lancamento.png)

</details>

<details>
<summary>Agenda de dezembro</summary>

![Calendário com a conta de internet vencida no dia 12](docs/telas/agenda.png)

</details>

<details>
<summary>Orçamento mensal</summary>

![Limites de despesa e valores gastos por categoria](docs/telas/orcamento.png)

</details>

<details>
<summary>Gráficos</summary>

![Receitas, despesas e histórico de seis meses](docs/telas/graficos.png)

</details>

<details>
<summary>Categorias</summary>

![Árvore de receitas e despesas](docs/telas/categoria.png)

</details>

<details>
<summary>Transferência entre contas</summary>

![Formulário de transferência da conta corrente para outra conta](docs/telas/transferencia.png)

</details>

<a id="gear-tecnologias"></a>

## Tecnologias

O TCC descreve a instalação com JDK 7 e Tomcat 7. Para rodar o projeto hoje, usei o ambiente abaixo. Mantive os [fontes Java](src/br/edu/etep/pfc), as [páginas Facelets](WebContent) e os [modelos de relatório](src/br/edu/etep/pfc/relatorios) na estrutura do projeto de 2014.

| Parte | Tecnologia |
| --- | --- |
| Interface | JSF 2 (Mojarra 2.0.3), Facelets, PrimeFaces 3.0 e Bootstrap 2.0.4 |
| Aplicação | Java 8, Spring Security 3.0 e Hibernate 3.5.2 |
| Servidor | Apache Tomcat 8.5.100 |
| Banco de dados | MySQL 5.7.44 e Connector/J 5.1.49 |
| Relatórios | JasperReports 3.7.2, com saída em PDF e Excel XLS |
| Execução local | [Dockerfile](Dockerfile), [Docker Compose](compose.yaml) e Mailpit |

A compilação usa a versão estável do Mojarra 2.0.3 no lugar dos dois arquivos de desenvolvimento que guardei. O [inventário das bibliotecas](docs/dependencias.md) detalha a comparação com o acervo.

## Decisões técnicas

**O calendário da demonstração.** A classe [DataFinanceira](src/br/edu/etep/pfc/util/DataFinanceira.java) usa 15/12/2015 como referência para os lançamentos, a agenda e os gráficos. Por isso, na primeira vez que você abre a demonstração, a conta de internet está dois dias atrasada. As sessões e os links de recuperação de senha continuam usando o relógio real.

**Transferências entre contas.** O PFC registra a saída e a entrada na mesma transação. Transferir dinheiro da conta corrente para a poupança muda os dois saldos, mas mantém o total consolidado. A transferência fica fora das receitas, das despesas e dos limites do orçamento.

<a id="white_check_mark-testes"></a>

## Testes

A montagem da imagem executa os oito [testes de cálculo com JUnit](test/java/MovimentacaoTest.java). Para repetir os 31 cenários de integração, use Node.js 22 ou superior, npm, Compose, Chrome e o comando `pdftotext` do Poppler. Deixe a porta 12015 livre.

```sh
npm ci --prefix test
PFC_CHROME=1 npm --prefix test test
```

Para usar o Chromium do Playwright, após o `npm ci`, execute `test/node_modules/.bin/playwright install chromium` e depois `npm --prefix test test`.

O [roteiro de testes](docs/testes-1.2.md) descreve as conferências no navegador, no MySQL, nos e-mails e nos relatórios. Cada suíte cria e remove seu próprio ambiente de teste.

<a id="books-documentos"></a>

## Documentos

- [Trabalho de conclusão de curso](docs/2014%20-%20Trabalho%20de%20conclus%C3%A3o%20de%20curso%20-%20PFC%20-%20Danilo.pdf)
- [Artigo científico com o professor Antônio Egydio Graça](docs/Artigo%20cient%C3%ADfico%20-%20PFC%20-%20Personal%20Financial%20Control.pdf)
- [Plano de negócios](docs/2014%20-%20Plano%20de%20neg%C3%B3cios%20-%20PFC%20-%20Danilo.pdf)
- [Nota sobre a revisão dos documentos e a restauração do sistema](docs/nota-historica.md)

## Origem e créditos

Em 2014, voltei à **ETEP Faculdades**, em Jacareí (SP), para concluir o último módulo de Análise e Desenvolvimento de Sistemas. Foi lá que apresentei o PFC como meu trabalho de conclusão de curso.

Aprendi boa parte do que usei aqui seguindo o livro *Programação Java para a Web*, de Décio Heinzelmann Luckow e Alexandre Altair de Melo. Usei o **FinanceiroWeb**, projeto do livro, como base para o PFC. Os [créditos](CREDITOS.md) indicam o código que adaptei e onde encontrar os exemplos da primeira edição.

Ao recuperar o projeto, quis ver como ele ficaria se eu tivesse continuado a desenvolvê-lo em 2015. Daí vieram as versões **1.1 e 1.2**, com transferências, parcelamento, agenda de vencimentos e orçamento mensal. A [nota histórica](docs/nota-historica.md) separa essas mudanças do que entreguei em 2014.

A licença Creative Commons Atribuição 2.5 Brasil indicada no [arquivo de créditos](CREDITOS.md#fontes-adaptados) se aplica aos fontes identificados do FinanceiroWeb. As bibliotecas mantêm suas próprias licenças.

[Danilo de Carvalho Silva](https://github.com/ddcsilva) · ETEP Faculdades · Jacareí, SP · 2014
