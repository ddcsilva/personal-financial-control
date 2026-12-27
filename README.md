# PFC — Personal Financial Control

![Java 8](https://img.shields.io/badge/Java%208-57606A?style=flat)
![JSF 2](https://img.shields.io/badge/JSF%202-57606A?style=flat)
![PrimeFaces 3](https://img.shields.io/badge/PrimeFaces%203-57606A?style=flat)
![Hibernate 3.5](https://img.shields.io/badge/Hibernate%203.5-57606A?style=flat)
![Tomcat 8.5](https://img.shields.io/badge/Tomcat%208.5-57606A?style=flat)
![MySQL 5.7](https://img.shields.io/badge/MySQL%205.7-57606A?style=flat)
![Docker Compose](https://img.shields.io/badge/Docker%20Compose-57606A?style=flat)

I built PFC to see how much I could spend before my next paycheck. Each account has its own statement. You can group expenses by category, check upcoming bills and print a monthly summary.

[Getting started](#getting-started) · [December 2015](#december-2015) · [Gallery](#gallery) · [Tech stack](#tech-stack) · [Tests](#tests) · [Capstone and paper](#documents) · [Português](README.pt-BR.md)

![Marina’s checking account on December 15, 2015, with the monthly summary and upcoming transactions](docs/telas/principal.png)

<a id="rocket-como-executar"></a>

## Getting started

> **Run PFC locally with fictional data and a throwaway password.** The application uses legacy libraries. Compose limits access to the local machine and Mailpit captures test emails.
>
> If you have a version 1.0 database, [back it up before upgrading](docs/guia.md#atualizar-uma-base-da-versão-10). The original version cannot read the migrated passwords.

Use Git and Docker with the Compose plugin. The first build needs internet access to download images and libraries. From the directory where you want to keep the project, run

```sh
git clone https://github.com/ddcsilva/Personal-Financial-Control.git personal-financial-control
cd personal-financial-control
docker compose --env-file demo.env up -d --build
```

Wait for MySQL and Tomcat to start, then open **[the demo on port 2015](http://127.0.0.1:2015/PFC/)**. The interface is in Brazilian Portuguese.

| Username | Password | Reference date |
| --- | --- | --- |
| `marina` | `pfc2015` | 15/12/2015 |

On first startup, PFC loads the transaction history into an empty database. Changes persist across restarts. Use `docker compose --env-file demo.env stop` to stop the demo and `docker compose --env-file demo.env up -d` to resume.

<a id="começar-com-uma-conta-nova"></a>

### Start with a new account

Run `docker compose up -d --build`, open [PFC on port 2014](http://localhost:2014/PFC/) and click **Registre-se**. This installation uses the current date and a separate database. Both installations can run at the same time. Use `docker compose stop` to stop only the regular installation.

The [user guide](docs/guia.md) explains how to split a purchase into installments, print a statement, reset a password through Mailpit and upgrade an older database.

<a id="calendar-dezembro-de-2015"></a>

## December 2015

In the demo, it’s Tuesday, **December 15, 2015**. Marina has paid the last installment on her laptop and gone to the movies at CenterVale. She’s still waiting for the second installment of her year-end bonus. Her internet bill was due on Saturday.

1. Sign in as `marina`. The balance in **Conta corrente** is **R$ 6.740,60**. The interface uses Brazilian currency formatting.
2. Open **Agenda**, select day **12** and click **Pagar** next to **Internet**. Keep the payment date at 15/12. Paying the R$ 89,00 bill brings the balance down to **R$ 6.651,60**.
3. In **Gráficos**, check **Incluir lançamentos futuros** and click **Consultar**. The projected month-end balance stays at **R$ 8.271,46** because it already included the overdue bill.
4. To undo the payment, return to day 12 in **Agenda** and click **Reabrir**.

[Marina’s history](src/br/edu/etep/pfc/util/Demonstracao.java) spans January 2014 through December 2015. Her checking account, savings account and cash wallet contain 748 entries, including both sides of 48 transfers. She also has 144 monthly spending limits by category.

<a id="camera-galeria"></a>

## Gallery

Expand each item to see the screen with Marina’s data.

<details>
<summary>Sign in</summary>

![Sign-in screen with the demo credentials](docs/telas/login.png)

</details>

<details>
<summary>Account balances</summary>

![Opening and current balances for each account and the combined total](docs/telas/conta.png)

</details>

<details>
<summary>Transactions and statements</summary>

![Transaction form and statement with a running balance](docs/telas/lancamento.png)

</details>

<details>
<summary>December calendar</summary>

![Calendar showing the overdue internet bill on December 12](docs/telas/agenda.png)

</details>

<details>
<summary>Monthly budget</summary>

![Spending limits and actual expenses by category](docs/telas/orcamento.png)

</details>

<details>
<summary>Charts</summary>

![Income and expenses over six months](docs/telas/graficos.png)

</details>

<details>
<summary>Categories</summary>

![Income and expense categories grouped in a tree](docs/telas/categoria.png)

</details>

<details>
<summary>Transfers</summary>

![Transfer form with the checking account selected as the source](docs/telas/transferencia.png)

</details>

<a id="gear-tecnologias"></a>

## Tech stack

The capstone describes an installation with JDK 7 and Tomcat 7. The table lists the environment I used for the restoration. The [Java source](src/br/edu/etep/pfc), [Facelets pages](WebContent) and [report templates](src/br/edu/etep/pfc/relatorios) retain their 2014 directory structure.

| Component | Technology |
| --- | --- |
| Interface | JSF 2 (Mojarra 2.0.3), Facelets, PrimeFaces 3.0 and Bootstrap 2.0.4 |
| Application | Java 8, Spring Security 3.0 and Hibernate 3.5.2 |
| Server | Apache Tomcat 8.5.100 |
| Database | MySQL 5.7.44 and Connector/J 5.1.49 |
| Reports | JasperReports 3.7.2 with PDF and Excel XLS output |
| Local setup | [Dockerfile](Dockerfile), [Docker Compose](compose.yaml) and Mailpit |

The build uses the stable Mojarra 2.0.3 release in place of the two development builds I kept. The [library inventory](docs/dependencias.md) compares these dependencies with the original files.

## Technical decisions

**Keeping the demo in 2015.** [DataFinanceira](src/br/edu/etep/pfc/util/DataFinanceira.java) sets the reference date for transactions, the calendar and charts to December 15, 2015. That makes the internet bill two days overdue on a fresh demo. Sessions and password reset links still use the actual time.

**Transfers between accounts.** PFC records the debit and credit in one database transaction. Moving money from checking to savings changes both balances while keeping the combined balance intact. Transfers do not count toward income, expenses or spending limits.

<a id="white_check_mark-testes"></a>

## Tests

The image build runs eight [JUnit tests](test/java/MovimentacaoTest.java). To run the 31 integration scenarios, use Node.js 22 or later, npm, Compose, Chrome and Poppler’s `pdftotext` command. Keep port 12015 free.

```sh
npm ci --prefix test
PFC_CHROME=1 npm --prefix test test
```

To use Playwright’s Chromium instead, run `test/node_modules/.bin/playwright install chromium` after `npm ci`, then run `npm --prefix test test`.

The [test guide](docs/testes-1.2.md) covers the browser, MySQL, emails and reports. Each suite creates and removes its own test environment.

<a id="books-documentos"></a>

## Documents

- [Undergraduate capstone project](docs/2014%20-%20Trabalho%20de%20conclus%C3%A3o%20de%20curso%20-%20PFC%20-%20Danilo.pdf)
- [Research paper co-authored with Professor Antônio Egydio Graça](docs/Artigo%20cient%C3%ADfico%20-%20PFC%20-%20Personal%20Financial%20Control.pdf)
- [Business plan](docs/2014%20-%20Plano%20de%20neg%C3%B3cios%20-%20PFC%20-%20Danilo.pdf)
- [Notes on the revised documents and software restoration](docs/nota-historica.md)

## Origin and credits

In 2014, I returned to **ETEP Faculdades** in Jacareí, São Paulo, Brazil, to complete the final module of my Systems Analysis and Development degree. I presented PFC there as my capstone project.

I learned much of what I used here by working through *Programação Java para a Web* by Décio Heinzelmann Luckow and Alexandre Altair de Melo. I based PFC on **FinanceiroWeb**, the sample application from the book. The [credits](CREDITOS.md) identify the code I adapted and link to the first edition’s examples.

When I restored PFC, I wanted to see how it might have evolved in 2015. I built versions **1.1 and 1.2** during the restoration, adding transfers, installments, a bill calendar and monthly budgets. The [historical note](docs/nota-historica.md) distinguishes these additions from the work I submitted in 2014.

The Creative Commons Attribution 2.5 Brazil license listed in the [credits](CREDITOS.md#fontes-adaptados) applies to the identified FinanceiroWeb sources. The libraries retain their own licenses.

[Danilo de Carvalho Silva](https://github.com/ddcsilva) · ETEP Faculdades · Jacareí, SP · 2014
