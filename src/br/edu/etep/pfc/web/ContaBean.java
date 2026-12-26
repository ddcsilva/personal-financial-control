/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.web;

import br.edu.etep.pfc.util.DataFinanceira;

import java.util.Map;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;

import br.edu.etep.pfc.planejamento.PlanejamentoRN;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.conta.ContaRN;
import br.edu.etep.pfc.lancamento.LancamentoRN;
import br.edu.etep.pfc.util.UtilException;
import br.edu.etep.pfc.web.filter.ContextoUtil;
import br.edu.etep.pfc.web.util.RelatorioUtil;

@ManagedBean(name = "contaBean")
@RequestScoped
public class ContaBean {

	private Conta contaSelecionada = new Conta();
	private List<Conta> lista = null;
	private Map<Integer, BigDecimal> saldos;

	public Map<Integer, BigDecimal> getSaldos() {
		if (saldos == null) {
			saldos = new LancamentoRN().movimentos(ContextoUtil.getContextoBean().getUsuarioLogado(), DataFinanceira.data());
			for (Conta c : getLista()) {
				BigDecimal inicial = new BigDecimal(Float.toString(c.getSaldoInicialConta()));
				saldos.put(c.getCodigoConta(), inicial.add(saldos.getOrDefault(c.getCodigoConta(), BigDecimal.ZERO)));
			}
		}
		return saldos;
	}

	public BigDecimal getConsolidado() {
		BigDecimal soma = BigDecimal.ZERO;
		for (BigDecimal saldo : getSaldos().values()) soma = soma.add(saldo);
		return soma;
	}

	public void salvar() {
		ContextoBean contexto = ContextoUtil.getContextoBean();
		ContaRN rn = new ContaRN();
		Conta conta = contaSelecionada;
		if (contaSelecionada.getCodigoConta() != null && contaSelecionada.getCodigoConta() > 0) {
			conta = rn.carregar(contaSelecionada.getCodigoConta());
			if (conta == null || !conta.getUsuario().getCodigoUsuario().equals(contexto.getUsuarioLogado().getCodigoUsuario())) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Conta indisponível."));
				return;
			}
			conta.setSaldoInicialConta(contaSelecionada.getSaldoInicialConta());
		} else {
			conta.setUsuario(contexto.getUsuarioLogado());
			conta.setFavoritaConta(getLista().isEmpty());
		}
		conta.setDescricaoConta(contaSelecionada.getDescricaoConta().trim());
		rn.salvar(conta);
		contaSelecionada = new Conta();
		lista = null;
	}

	private boolean mesmaConta() {
		if (ContextoUtil.mesmaLinha(contaSelecionada.getCodigoConta())) return true;
		contaSelecionada = new Conta();
		return false;
	}

	public void editar() {
		mesmaConta();
	}

	public void excluir() {
		if (!mesmaConta()) return;
		FacesContext context = FacesContext.getCurrentInstance();
		if (getLista().size() == 1) {
			context.addMessage(null, new FacesMessage("Mantenha pelo menos uma conta."));
		} else if (new PlanejamentoRN().temOrcamento(contaSelecionada)) {
			ContextoUtil.aviso("A conta possui orçamentos. Remova os limites antes de excluir.");
		} else if (new LancamentoRN().temLancamentos(contaSelecionada)) {
			context.addMessage(null, new FacesMessage("A conta possui lançamentos e não pode ser excluída."));
		} else {
			boolean favorita = contaSelecionada.isFavoritaConta();
			ContaRN rn = new ContaRN();
			rn.excluir(contaSelecionada);
			lista = null;
			if (favorita) rn.tornarFavorita(getLista().get(0));
		}
		contaSelecionada = new Conta();
	}

	public void tornarFavorita() {
		if (!mesmaConta()) return;
		ContaRN contaRN = new ContaRN();
		contaRN.tornarFavorita(this.contaSelecionada);
		this.contaSelecionada = new Conta();
	}

	public Conta getContaSelecionada() {
		return contaSelecionada;
	}

	public void setContaSelecionada(Conta contaSelecionada) {
		this.contaSelecionada = contaSelecionada;
	}

	public List<Conta> getLista() {
		if (this.lista == null) {
			ContextoBean contextoBean = ContextoUtil.getContextoBean();

			ContaRN contaRN = new ContaRN();
			this.lista = contaRN.listar(contextoBean.getUsuarioLogado());
		}
		return lista;
	}

	public void setLista(List<Conta> lista) {
		this.lista = lista;
	}

	public void imprimir(int tipoRelatorio) {
		FacesContext context = FacesContext.getCurrentInstance();
		ContextoBean contextoBean = ContextoUtil.getContextoBean();
		String usuario = contextoBean.getUsuarioLogado().getLoginUsuario();
		String nomeRelatorioJasper = "contas";
		String nomeRelatorioSaida = usuario + "_contas";
		RelatorioUtil relatorioUtil = new RelatorioUtil();
		HashMap<String, Object> parametrosRelatorio = new HashMap<>();
		parametrosRelatorio.put("codigoUsuario", contextoBean.getUsuarioLogado().getCodigoUsuario());
		try {
			relatorioUtil.enviar(parametrosRelatorio, nomeRelatorioJasper, nomeRelatorioSaida, tipoRelatorio);
		} catch (UtilException e) {
			context.addMessage(null, new FacesMessage(e.getMessage()));
		}
	}
}
