# PFC — Personal Financial Control :ledger:

![Java 8](https://img.shields.io/badge/Java-8-B84716?logo=openjdk&logoColor=white)
![JSF 2](https://img.shields.io/badge/JSF-2-225581)
![PrimeFaces 3](https://img.shields.io/badge/PrimeFaces-3-465563)
![Hibernate 3.5](https://img.shields.io/badge/Hibernate-3.5-80612C?logo=hibernate&logoColor=white)
![Apache Tomcat 8.5](https://img.shields.io/badge/Tomcat-8.5-976314?logo=apachetomcat&logoColor=white)
![MySQL 5.7](https://img.shields.io/badge/MySQL-5.7-00618A?logo=mysql&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker-Compose-0864C7?logo=docker&logoColor=white)

Em 2014, voltei à **ETEP Faculdades**, em Jacareí (SP), para concluir o último módulo de Análise e Desenvolvimento de Sistemas. Foi lá que apresentei o PFC como meu trabalho de conclusão de curso.

A ideia era abrir a conta corrente e ver quanto ainda dava para gastar até o próximo salário. No PFC, cada conta tem seu extrato. Dá para separar os gastos por categoria, conferir o que vence nos próximos dias e imprimir o movimento do mês.

Aprendi boa parte do que usei aqui seguindo o livro *Programação Java para a Web*, de Décio Heinzelmann Luckow e Alexandre Altair de Melo. Usei o **FinanceiroWeb**, projeto do livro, como base para o PFC. Os [créditos](CREDITOS.md) indicam o código que adaptei e onde encontrar os exemplos da primeira edição.

[Dezembro de 2015](#calendar-dezembro-de-2015) · [Galeria](#camera-galeria) · [Tecnologias](#gear-tecnologias) · [Como executar](#rocket-como-executar) · [Testes](#white_check_mark-testes) · [TCC e artigo](#books-documentos)

![Conta corrente da Marina em 15 de dezembro de 2015, com o resumo do mês e os lançamentos até o Natal](docs/telas/principal.png)

:warning: **Use o PFC apenas no seu computador, com dados fictícios e uma senha descartável.** O projeto conserva bibliotecas antigas. O Compose limita o acesso à máquina local e o Mailpit recebe os e-mails de teste.

## :calendar: Dezembro de 2015

Ao recuperar o projeto, quis ver como ele ficaria se eu tivesse continuado a desenvolvê-lo em 2015. Daí vieram as versões **1.1 e 1.2**, com transferências, parcelamento, agenda de vencimentos e orçamento mensal. A [nota histórica](docs/nota-historica.md) separa essas mudanças do que entreguei em 2014.

Na demonstração, é terça-feira, **15 de dezembro de 2015**. Marina já pagou a última parcela do notebook, foi ao cinema no CenterVale e ainda tem a segunda parte do 13º para receber. A conta de internet venceu no sábado.

1. Entre como `marina` e confira o saldo de **R$ 6.740,60** na conta corrente.
2. Abra **Agenda**, selecione o dia **12** e clique em **Pagar** na linha **Internet**. Mantenha a data de baixa em 15/12. Os R$ 89,00 saem da conta e o saldo passa para **R$ 6.651,60**.
3. Em **Gráficos**, marque **Incluir lançamentos futuros** e clique em **Consultar**. A projeção para o fim do mês continua em **R$ 8.271,46**. Ela já levava em conta a despesa em atraso.
4. Para desfazer o pagamento, volte ao dia 12 na **Agenda** e clique em **Reabrir**.

O [histórico da Marina](src/br/edu/etep/pfc/util/Demonstracao.java) cobre janeiro de 2014 a dezembro de 2015. São 748 lançamentos na conta corrente, na poupança e na carteira, incluindo as duas pontas de 48 transferências. Há também 144 limites mensais por categoria.

## :camera: Galeria

| Acesso | Saldos das três contas |
| --- | --- |
| [![Tela de login com os dados de acesso da demonstração](docs/telas/login.png)](docs/telas/login.png) | [![Contas com saldo inicial, saldo atual e total consolidado](docs/telas/conta.png)](docs/telas/conta.png) |
| **Lançamentos e extrato** | **Agenda de dezembro** |
| [![Cadastro de lançamento e extrato com saldo por movimento](docs/telas/lancamento.png)](docs/telas/lancamento.png) | [![Calendário com a conta de internet vencida no dia 12](docs/telas/agenda.png)](docs/telas/agenda.png) |
| **Orçamento mensal** | **Gráficos** |
| [![Limites de despesa e valores gastos por categoria](docs/telas/orcamento.png)](docs/telas/orcamento.png) | [![Receitas, despesas e histórico de seis meses](docs/telas/graficos.png)](docs/telas/graficos.png) |
| **Categorias** | **Transferência entre contas** |
| [![Árvore de receitas e despesas](docs/telas/categoria.png)](docs/telas/categoria.png) | [![Formulário de transferência da conta corrente para outra conta](docs/telas/transferencia.png)](docs/telas/transferencia.png) |

## :gear: Tecnologias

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

## :rocket: Como executar

Use Git e Docker com o plugin Compose. A primeira montagem precisa de internet para baixar as imagens e as bibliotecas. Na pasta onde quer guardar o projeto, execute

```sh
git clone https://github.com/ddcsilva/personal-financial-control.git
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

## :white_check_mark: Testes

A montagem da imagem executa os oito [testes de cálculo com JUnit](test/java/MovimentacaoTest.java). Para repetir os 31 cenários de integração, use Node.js 22 ou superior, npm, Compose, Chrome e o comando `pdftotext` do Poppler. Deixe a porta 12015 livre.

```sh
npm ci --prefix test
PFC_CHROME=1 npm --prefix test test
```

Para usar o Chromium do Playwright, após o `npm ci`, execute `test/node_modules/.bin/playwright install chromium` e depois `npm --prefix test test`.

O [roteiro de testes](docs/testes-1.2.md) descreve as conferências no navegador, no MySQL, nos e-mails e nos relatórios. Cada suíte cria e remove seu próprio ambiente de teste.

## :books: Documentos

- [Trabalho de conclusão de curso](docs/2014%20-%20Trabalho%20de%20conclus%C3%A3o%20de%20curso%20-%20PFC%20-%20Danilo.pdf)
- [Artigo científico com o professor Antônio Egydio Graça](docs/Artigo%20cient%C3%ADfico%20-%20PFC%20-%20Personal%20Financial%20Control.pdf)
- [Plano de negócios](docs/2014%20-%20Plano%20de%20neg%C3%B3cios%20-%20PFC%20-%20Danilo.pdf)
- [Nota sobre a revisão dos documentos e a restauração do sistema](docs/nota-historica.md)
