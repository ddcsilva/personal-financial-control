/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.web.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRExporter;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRHtmlExporter;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRXlsExporter;
import net.sf.jasperreports.engine.export.oasis.JROdtExporter;

import br.edu.etep.pfc.util.UtilException;

public class RelatorioUtil {

	public static final int	RELATORIO_PDF = 1;
	public static final int	RELATORIO_EXCEL = 2;
	public static final int	RELATORIO_HTML = 3;
	public static final int	RELATORIO_PLANILHA_OPEN_OFFICE = 4;

	public void enviar(HashMap<String, Object> parametrosRelatorio, String nomeRelatorioJasper, String nomeRelatorioSaida, int tipoRelatorio) throws UtilException {
		String modelo = "/br/edu/etep/pfc/relatorios/" + nomeRelatorioJasper + ".jasper";
		try (InputStream jasper = RelatorioUtil.class.getResourceAsStream(modelo)) {
			if (jasper == null) {
				throw new UtilException("Arquivo do relatório não encontrado: " + modelo);
			}
			JasperPrint impressoraJasper;
			try (Connection conexao = this.getConexao()) {
				impressoraJasper = JasperFillManager.fillReport(jasper, parametrosRelatorio, conexao);
			}
			if (impressoraJasper.getPages().isEmpty()) {
				throw new UtilException("Nenhum lançamento no período selecionado.");
			}
			JRExporter tipoArquivoExportado;
			String extensaoArquivoExportado;

			switch (tipoRelatorio) {
				case RelatorioUtil.RELATORIO_PDF :
					tipoArquivoExportado = new JRPdfExporter();
					extensaoArquivoExportado = "pdf";
					break;
				case RelatorioUtil.RELATORIO_HTML :
					tipoArquivoExportado = new JRHtmlExporter();
					extensaoArquivoExportado = "html";
					break;
				case RelatorioUtil.RELATORIO_EXCEL :
					tipoArquivoExportado = new JRXlsExporter();
					extensaoArquivoExportado = "xls";
					break;
				case RelatorioUtil.RELATORIO_PLANILHA_OPEN_OFFICE :
					tipoArquivoExportado = new JROdtExporter();
					extensaoArquivoExportado = "ods";
					break;
				default :
					tipoArquivoExportado = new JRPdfExporter();
					extensaoArquivoExportado = "pdf";
					break;
			}
			ByteArrayOutputStream arquivo = new ByteArrayOutputStream();
			tipoArquivoExportado.setParameter(JRExporterParameter.JASPER_PRINT, impressoraJasper);
			tipoArquivoExportado.setParameter(JRExporterParameter.OUTPUT_STREAM, arquivo);
			tipoArquivoExportado.exportReport();

			FacesContext faces = FacesContext.getCurrentInstance();
			ExternalContext resposta = faces.getExternalContext();
			resposta.responseReset();
			resposta.setResponseContentType("xls".equals(extensaoArquivoExportado)
					? "application/vnd.ms-excel" : "application/" + extensaoArquivoExportado);
			resposta.setResponseHeader("Content-Disposition", "attachment; filename=\"" + nomeRelatorioSaida + "." + extensaoArquivoExportado + "\"");
			resposta.setResponseContentLength(arquivo.size());
			arquivo.writeTo(resposta.getResponseOutputStream());
			faces.responseComplete();
		} catch (JRException | IOException | SQLException e) {
			throw new UtilException("Não foi possível gerar o relatório.", e);
		}
	}

	private Connection getConexao() throws UtilException {
		java.sql.Connection conexao = null;
		try {
			Context initContext = new InitialContext();
			Context envContext = (Context) initContext.lookup("java:/comp/env/");
			javax.sql.DataSource ds = (javax.sql.DataSource) envContext.lookup("jdbc/PFCDB");
			conexao = (java.sql.Connection) ds.getConnection();
		} catch (NamingException e) {
			throw new UtilException("Não foi possível encontrar o nome da conexão do banco.", e);
		} catch (SQLException e) {
			throw new UtilException("Ocorreu um erro de SQL.", e);
		}
		return conexao;
	}
}
