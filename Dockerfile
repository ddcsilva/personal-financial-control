FROM docker.io/library/tomcat:8.5.100-jdk8-temurin AS builder
WORKDIR /build
COPY docker/dependencias.lock docker/baixar-dependencias.sh ./
RUN sh baixar-dependencias.sh

COPY src/ src/
RUN mkdir classes && find src -name '*.java' > sources.txt && \
    javac -encoding ISO-8859-1 -cp '/usr/local/tomcat/lib/*:lib/*:web-lib/*' -d classes @sources.txt && \
    cd src && find . \( -name '*.properties' -o -name 'hibernate.cfg.xml' \) -exec cp --parents {} ../classes/ \;

COPY test/java/ test/
RUN mkdir test-classes && javac -encoding UTF-8 -cp 'classes:web-lib/*:test-lib/*' -d test-classes test/*.java && \
    java -cp 'classes:test-classes:web-lib/*:test-lib/*' org.junit.runner.JUnitCore br.edu.etep.pfc.lancamento.MovimentacaoTest

# Recompila os modelos JRXML com o JasperReports 3.7.2.
COPY docker/CompilarRelatorios.java .
RUN mkdir -p classes/br/edu/etep/pfc/relatorios && \
    javac -cp 'web-lib/*' CompilarRelatorios.java && \
    java -cp '.:web-lib/*' CompilarRelatorios src/br/edu/etep/pfc/relatorios/*.jrxml

FROM docker.io/library/tomcat:8.5.100-jre8-temurin
# As medidas da fonte padrão do Linux cortam os títulos dos modelos de 2014.
RUN curl -fsSL --retry 3 -o /tmp/fonts.deb https://deb.debian.org/debian/pool/main/f/fonts-liberation2/fonts-liberation2_2.1.5-1_all.deb && \
    echo '35ffaa54f117e633e89a5da89af235a073b34dbe582726fbf6989568f7fd9bda  /tmp/fonts.deb' | sha256sum -c - && \
    dpkg -i /tmp/fonts.deb && rm /tmp/fonts.deb && \
    echo 'net.sf.jasperreports.default.font.name=Liberation Sans' > lib/jasperreports.properties

RUN groupadd -r tomcat && useradd -r -g tomcat -d "$CATALINA_HOME" tomcat && \
    mkdir -p webapps/ROOT conf/Catalina/localhost && \
    echo '<% response.sendRedirect("/PFC/"); %>' > webapps/ROOT/index.jsp && \
    chown -R tomcat:tomcat work temp logs conf
COPY --from=builder /build/lib/ lib/
COPY docker/PFC.xml conf/Catalina/localhost/
COPY WebContent/ webapps/PFC/
COPY --from=builder /build/web-lib/ webapps/PFC/WEB-INF/lib/
COPY --from=builder /build/classes/ webapps/PFC/WEB-INF/classes/
USER tomcat
CMD ["catalina.sh", "run"]
