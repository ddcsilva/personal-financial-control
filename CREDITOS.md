# Créditos do PFC

Desenvolvi o **Personal Financial Control** como trabalho de conclusão de curso na ETEP Faculdades, em Jacareí (SP), em 2014. Meu orientador foi o professor Antônio Egydio Graça.

**Danilo de Carvalho Silva**

## A base do projeto

LUCKOW, Décio Heinzelmann e MELO, Alexandre Altair de. *Programação Java para a Web*. 1ª ed. São Paulo, Novatec, 2010. ISBN 978-85-7522-238-6.

Segui o exemplo **FinanceiroWeb** do livro. A divisão entre telas JSF, regras de negócio e acesso ao banco com Hibernate veio desse exemplo. Adaptei o cadastro de usuários, contas e categorias, os lançamentos e a consulta do extrato para o PFC.

Para conferir os fontes durante a restauração, consultei a [página da primeira edição na Novatec, arquivada em 2014](https://web.archive.org/web/20140701100225/http://www.novatec.com.br/livros/javaparaweb/). O [pacote de exemplos da editora](https://web.archive.org/web/20130201192044id_/https://www.novatec.com.br/livros/javaparaweb/programacaojavaparaaweb.zip) contém o arquivo `programacaojavaparaaweb/FinanceiroWeb_fontes.zip`. O [sumário da primeira edição](https://s3.novatec.com.br/sumarios/sumario-9788575222386.pdf#page=2) acompanha a construção do projeto.

O SHA-256 do pacote externo `programacaojavaparaaweb.zip` consultado é `147347a4e9eb7d9db026f6fd4c1ee4874eeadc68d90d1d3a247ea82dd039e12c`.

### Fontes adaptados

Os cabeçalhos do FinanceiroWeb identificam os autores, a Editora Novatec (2010) e a licença [Creative Commons Atribuição 2.5 Brasil](https://creativecommons.org/licenses/by/2.5/br/deed.pt-br). A indicação acompanha os arquivos adaptados no PFC.

- Entidades, interfaces, consultas e regras de [categorias](src/br/edu/etep/pfc/categoria), [contas](src/br/edu/etep/pfc/conta), [lançamentos](src/br/edu/etep/pfc/lancamento) e [usuários](src/br/edu/etep/pfc/usuario).
- Classes de [acesso ao Hibernate e tratamento de exceções](src/br/edu/etep/pfc/util), [beans das páginas, conversor, filtros e utilitários](src/br/edu/etep/pfc/web).
- [Componente Facelets do extrato](WebContent/resources/components/util/extrato.xhtml).

Na restauração, refiz o desenho do cabeçalho, dos ícones e dos relatórios. Acrescentei, entre outras funções, o [planejamento mensal](src/br/edu/etep/pfc/planejamento), a [demonstração com dados fictícios](src/br/edu/etep/pfc/util/Demonstracao.java) e os [testes](test). A [nota histórica](docs/nota-historica.md) registra as mudanças em relação à entrega de 2014.

## Outros componentes

A folha de estilos [Bootstrap 2.0.4](WebContent/resources/css/bootstrap.css), © 2012 Twitter, Inc., conserva o aviso da [licença Apache 2.0](docs/licencas/Apache-2.0.txt). As [bibliotecas Java](docs/dependencias.md) mantêm suas próprias licenças. A licença dos exemplos do livro se refere aos fontes identificados acima e não se estende automaticamente ao restante do projeto nem aos documentos acadêmicos.
