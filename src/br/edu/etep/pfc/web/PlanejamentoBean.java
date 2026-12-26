package br.edu.etep.pfc.web;

import br.edu.etep.pfc.util.DataFinanceira;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;

import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.lancamento.Lancamento;
import br.edu.etep.pfc.planejamento.Orcamento;
import br.edu.etep.pfc.planejamento.PlanejamentoRN;
import br.edu.etep.pfc.web.filter.ContextoUtil;

@ManagedBean
@RequestScoped
public class PlanejamentoBean {
	@ManagedProperty("#{periodoBean}")
	private PeriodoBean mes;
	private Integer categoria, contaEnviada;
	private BigDecimal limite;
	private Date baixa = DataFinanceira.data();
	private List<Orcamento> limites;
	private List<Lancamento> agenda;
	private long[] pendencias;

	private long[] pendencias() {
		if (pendencias == null) pendencias = new PlanejamentoRN().pendencias(conta());
		return pendencias;
	}

	public long getEmAberto() { return pendencias()[0]; }
	public long getAtrasadas() { return pendencias()[1]; }

	private List<Dia> dias;
	private String consulta;

	private Conta conta() { return ContextoUtil.getContextoBean().getContaAtiva(); }
	public Integer getContaEnviada() { return ContextoUtil.getContextoBean().getCodigoContaAtiva(); }
	public void setContaEnviada(Integer valor) { contaEnviada = valor; }
	public void setMes(PeriodoBean valor) { mes = valor; }
	public Integer getCategoria() { return categoria; }
	public void setCategoria(Integer valor) { categoria = valor; }
	public BigDecimal getLimite() { return limite; }
	public void setLimite(BigDecimal valor) { limite = valor; }
	public Date getBaixa() { return baixa; }
	public void setBaixa(Date valor) { baixa = valor; }

	private boolean mesmaConta() {
		return contaEnviada != null && contaEnviada.equals(getContaEnviada()) || ContextoUtil.aviso("A conta mudou. Confira a conta ativa.");
	}

	// No postback o JSF pode ler a tabela antes de atualizar o período ou a conta.
	private void conferirConsulta() {
		String chave = getContaEnviada() + ":" + mes.getMes() + ":" + mes.isAbertos();
		if (!chave.equals(consulta)) {
			limites = null;
			agenda = null;
			dias = null;
			consulta = chave;
		}
	}

	public List<Orcamento> getLimites() {
		conferirConsulta();
		if (conta() == null) return java.util.Collections.emptyList();
		if (limites == null) limites = new PlanejamentoRN().listar(conta(), mes.periodo);
		return limites;
	}

	public List<Lancamento> getAgenda() {
		conferirConsulta();
		if (conta() == null) return java.util.Collections.emptyList();
		if (agenda == null) agenda = new PlanejamentoRN().agenda(conta(), mes.periodo, mes.isAbertos());
		return agenda;
	}

	public List<Lancamento> getDetalhes() {
		if (mes.getDia() == 0) return getAgenda();
		List<Lancamento> itens = new ArrayList<>();
		for (Lancamento l : getAgenda()) {
			if (new java.sql.Date(l.getDataAgenda().getTime()).toLocalDate().getDayOfMonth() == mes.getDia())
				itens.add(l);
		}
		return itens;
	}

	public void salvar() {
		if (!mesmaConta()) return;
		try {
			new PlanejamentoRN().salvar(conta(), mes.periodo, categoria, limite);
			limites = null;
			limite = null;
			ContextoUtil.aviso("Limite mensal salvo.");
		} catch (IllegalArgumentException e) {
			ContextoUtil.aviso(e.getMessage());
		}
	}

	public void remover() {
		if (!mesmaConta()) return;
		Integer codigo = codigo();
		if (codigo != null && new PlanejamentoRN().remover(conta(), mes.periodo, codigo)) {
			limites = null;
			ContextoUtil.aviso("Limite removido. Os lançamentos foram mantidos.");
		} else ContextoUtil.aviso("O orçamento mudou. Confira os limites.");
	}

	private Integer codigo() {
		String id = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("item");
		try { return Integer.valueOf(id); }
		catch (NumberFormatException e) { return null; }
	}

	public void alterarBaixa(boolean quitar) {
		if (!mesmaConta()) return;
		Integer codigo = codigo();
		if (codigo == null) return;
		try {
			new PlanejamentoRN().alterarBaixa(conta(), codigo, quitar, baixa);
			agenda = null;
			dias = null;
			ContextoUtil.aviso(quitar ? "Quitação registrada." : "Lançamento reaberto.");
		} catch (IllegalArgumentException e) {
			ContextoUtil.aviso(e.getMessage());
		}
	}

	public BigDecimal totalAberto(boolean receitas) {
		BigDecimal total = BigDecimal.ZERO;
		for (Lancamento l : getAgenda()) {
			if (l.isPendente() && l.isReceita() == receitas) total = total.add(l.getValor());
		}
		return total;
	}

	public List<Dia> getDias() {
		conferirConsulta();
		if (dias != null) return dias;
		dias = new ArrayList<>();
		int inicio = mes.periodo.atDay(1).getDayOfWeek().getValue() % 7;
		for (int i = 0; i < inicio; i++) dias.add(new Dia(null));
		for (int i = 1; i <= mes.periodo.lengthOfMonth(); i++) dias.add(new Dia(mes.periodo.atDay(i)));
		while (dias.size() % 7 != 0) dias.add(new Dia(null));
		if (!mes.isAbertos()) {
			for (Lancamento l : getAgenda()) {
				LocalDate data = new java.sql.Date(l.getDataAgenda().getTime()).toLocalDate();
				Dia dia = dias.get(inicio + data.getDayOfMonth() - 1);
				dia.movimentos++;
				if (l.isPendente()) dia.abertos++;
			}
		}
		return dias;
	}

	public static class Dia {
		private final LocalDate data;
		private int movimentos, abertos;
		Dia(LocalDate data) { this.data = data; }
		public Integer getNumero() { return data == null ? null : data.getDayOfMonth(); }
		public boolean isHoje() { return DataFinanceira.hoje().equals(data); }
		public int getMovimentos() { return movimentos; }
		public int getAbertos() { return abertos; }
	}
}
