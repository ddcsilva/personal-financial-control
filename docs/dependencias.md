# Bibliotecas do PFC

O [inventário de 2014](../docker/bibliotecas-2014.sha256) registra os nomes e os hashes SHA-256 dos 78 JARs encontrados em `WebContent/WEB-INF/lib`. O Git guarda o inventário. A montagem funciona mesmo sem essa pasta.

O [Dockerfile](../Dockerfile) executa o [script de download](../docker/baixar-dependencias.sh) antes de compilar o Java em ISO-8859-1. Cada linha de [dependencias.lock](../docker/dependencias.lock) informa o destino, o SHA-256 e o caminho no [Maven Central](https://repo.maven.apache.org/maven2/) ou a URL do arquivo original. Qualquer divergência interrompe a montagem.

| Destino | Uso |
| --- | --- |
| `web-lib` | 38 bibliotecas da aplicação, entre elas o jBCrypt 0.4 da restauração |
| `lib` | Connector/J 5.1.49 e JavaMail 1.4.7 para os recursos JNDI do Tomcat |
| `test-lib` | JUnit 4.6, usado somente durante a compilação e os testes |

## Comparação com o acervo

- **30 JARs idênticos.** O [ZIP do PrimeFaces 3.0](https://storage.googleapis.com/google-code-archive-downloads/v2/code.google.com/primefaces/primefaces-3.0.zip) vem do arquivo do Google Code. O script confere o ZIP e o JAR extraído. Outros 29 arquivos vieram do Maven Central, alguns com nomes diferentes. Por exemplo, `jta-1.1.jar` corresponde a `jboss-transaction-api-1.0.1.GA.jar`.
- **Quatro pacotes com as mesmas classes usadas pelo PFC.** JasperReports 3.7.2 e os dois JARs do SLF4J 1.6.0 têm empacotamento diferente, mas todas as classes coincidem. Do pacote `hibernate3.jar`, a montagem usa Core e Annotations 3.5.2-Final e Commons Annotations 3.2.0.Final. As classes desses três módulos também coincidem com as do acervo.
- **Dois pacotes de JSF.** A API e a implementação do Mojarra 2.0.3 substituem as compilações de desenvolvimento 2.0.3-SNAPSHOT.
- **42 arquivos fora da montagem.** Entre eles estão versões duplicadas de Collections, JTA e JSTL, ferramentas de serviços web, Log4j, Groovy e módulos opcionais do Spring. Os relatórios usam expressões Java. O menu consulta os papéis do usuário sem a extensão Facelets de terceiros. O Spring Security 3 continua controlando o acesso às páginas.

As bibliotecas mantêm suas licenças de origem. O ambiente histórico é para demonstração local com dados fictícios.
