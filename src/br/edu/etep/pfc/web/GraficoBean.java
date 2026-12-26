package br.edu.etep.pfc.web;

import br.edu.etep.pfc.util.DataFinanceira;

import java.sql.Date;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.lancamento.Lancamento;
import br.edu.etep.pfc.lancamento.LancamentoRN;
import br.edu.etep.pfc.lancamento.ResumoFinanceiro;
import br.edu.etep.pfc.web.filter.ContextoUtil;

@ManagedBean(name = "graficoBean")
@ViewScoped
public class GraficoBean extends PeriodoBean {

	private static final long serialVersionUID = 1L;
	private static final int MESES = 6;
	private boolean futuros;
	private transient ResumoFinanceiro resumo;
	private transient LocalDate corte;

	// Recalcula após o JSF processar tanto o filtro como a troca de conta no menu.
	public void atualizar() {
		Conta conta = ContextoUtil.getContextoBean().getContaAtiva();
		LocalDate hoje = DataFinanceira.hoje();
		corte = periodo.atEndOfMonth();
		if (!futuros && corte.isAfter(hoje)) corte = hoje;

		Date inicio = Date.valueOf(periodo.minusMonths(MESES - 1).atDay(1));
		Date fim = Date.valueOf(corte);
		LancamentoRN rn = new LancamentoRN();
		boolean projetar = futuros && !periodo.isBefore(DataFinanceira.mes());
		List<Lancamento> itens = projetar ? rn.listar(conta, inicio, fim) : rn.realizados(conta, inicio, fim);
		resumo = new ResumoFinanceiro(periodo, MESES, rn.saldo(conta, fim, projetar), itens);
	}

	public boolean isFuturos() { return futuros; }
	public void setFuturos(boolean futuros) { this.futuros = futuros; }
	public String getDataCorte() { return corte.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")); }
	public boolean isProjecao() { return futuros && !periodo.isBefore(DataFinanceira.mes()); }
	public boolean isMesFuturo() { return periodo.isAfter(DataFinanceira.mes()); }
	public ResumoFinanceiro getResumo() { return resumo; }
}
