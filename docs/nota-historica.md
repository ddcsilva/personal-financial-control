# O PFC na ETEP Faculdades

Em 2014, Danilo de Carvalho Silva apresentou o *Personal Financial Control* (PFC) como trabalho de conclusão do curso de Tecnologia em Análise e Desenvolvimento de Sistemas da ETEP Faculdades, em Jacareí (SP). O professor Antônio Egydio Graça orientou o TCC e assina o artigo científico com Danilo. O professor Cláudio Leonetti orientou o plano de negócios.

O projeto financeiro do livro *Programação Java para a Web*, de Décio Heinzelmann Luckow e Alexandre Altair de Melo, serviu de referência para o desenvolvimento do PFC. A [bibliografia do TCC](2014%20-%20Trabalho%20de%20conclus%C3%A3o%20de%20curso%20-%20PFC%20-%20Danilo.pdf#page=54) citava apenas Luckow. A edição revista dá crédito aos dois autores da obra publicada pela Novatec em 2010 (1ª edição, ISBN 978-85-7522-238-6).

## Edição para o portfólio

Os três PDFs conservam a paginação, as fontes, as tabelas e as figuras de 2014. A revisão corrigiu trechos de redação, grafia e numeração. Para preservar a privacidade dos envolvidos, foram retirados o e-mail de contato, o endereço completo e os nomes de familiares. As páginas indicadas abaixo seguem a contagem do leitor de PDF.

Na [página 41 do TCC](2014%20-%20Trabalho%20de%20conclus%C3%A3o%20de%20curso%20-%20PFC%20-%20Danilo.pdf#page=41), a seção 3.1 terminava antes de enumerar os pontos positivos e negativos do sistema. A seção 3.2 tinha apenas o título. Os dois parágrafos que completam essas seções sintetizam as [páginas 3 e 4 do artigo científico](Artigo%20cient%C3%ADfico%20-%20PFC%20-%20Personal%20Financial%20Control.pdf#page=3) e as [considerações finais do TCC](2014%20-%20Trabalho%20de%20conclus%C3%A3o%20de%20curso%20-%20PFC%20-%20Danilo.pdf#page=53). Uma nota no rodapé identifica o acréscimo. Na página 50, o título do capítulo 4 foi recuperado a partir do sumário e da página seguinte.

O resumo em português serviu de base para a revisão do texto em inglês. As correções na seção sobre a história do computador seguem os registros do Computer History Museum sobre [Leibniz](https://www.computerhistory.org/revolution/calculators/1/49) e [Zuse](https://www.computerhistory.org/tdih/may/12/) e o relato da Universidade Harvard sobre o [Mark I](https://news.harvard.edu/gazette/story/2011/10/first-programmable-computer/).

O [plano de negócios](2014%20-%20Plano%20de%20neg%C3%B3cios%20-%20PFC%20-%20Danilo.pdf#page=15) descreve a versão 1.0 e apresenta projeções para o exercício acadêmico. O gráfico da página 18 não indica a fonte dos dados. Nas páginas 27 e 28, há diferenças entre a remuneração unitária e o total informado e entre as despesas variáveis e os valores usados no cálculo do ponto de equilíbrio. A edição preserva os números de 2014 porque o documento não explica as premissas desses cálculos.

## Restauração do sistema

O artigo de 2014 já descrevia gráficos por categoria e um histórico de lançamentos. Durante a restauração, essas telas ganharam uma implementação própria em JSF e CSS.

As versões **1.1 e 1.2** foram desenvolvidas durante a restauração, anos depois da entrega do TCC. Elas exploram melhorias que o projeto poderia ter recebido em 2015.

- A **1.1** acrescentou edição do perfil, recuperação de senha, transferências, lançamentos recorrentes e parcelados e filtros no extrato.
- A **1.2** incorporou uma agenda de vencimentos, orçamentos por categoria, saldo consolidado e novas opções de relatório.

O capítulo 3 do TCC conserva o roteiro de instalação da época, com Windows, JDK 7 e Tomcat 7. O [README](../README.md) explica como executar a demonstração local. O [roteiro de testes](testes-1.2.md) descreve as verificações da versão restaurada.
