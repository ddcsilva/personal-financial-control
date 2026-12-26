package br.edu.etep.pfc.web;

import br.edu.etep.pfc.util.DataFinanceira;

import java.io.Serializable;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

@ManagedBean
@ViewScoped
public class PeriodoBean implements Serializable {
	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/uuuu");
	private static final DateTimeFormatter TITULO = DateTimeFormatter.ofPattern("MMMM 'de' uuuu", new Locale("pt", "BR"));

	protected YearMonth periodo = DataFinanceira.mes();

	private boolean abertos;
	private int dia;

	public PeriodoBean() {
		abertos = "sim".equals(javax.faces.context.FacesContext.getCurrentInstance()
				.getExternalContext().getRequestParameterMap().get("abertas"));
	}

	public int getDia() { return dia; }
	public void selecionarDia(int numero) { dia = numero; }

	public boolean isAbertos() { return abertos; }
	public void alternar() { abertos = !abertos; dia = 0; }
	public String getTitulo() { return periodo.format(TITULO); }
	public void anterior() {
		if (periodo.isAfter(YearMonth.of(1900, 1))) periodo = periodo.minusMonths(1);
	}

	public void proximo() {
		if (periodo.isBefore(YearMonth.of(9999, 12))) periodo = periodo.plusMonths(1);
	}

	public String getMes() { return periodo.format(MES); }
	public void setMes(String mes) { dia = 0; periodo = YearMonth.parse(mes, MES); }
}
