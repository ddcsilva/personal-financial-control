/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.web;

import br.edu.etep.pfc.util.DataFinanceira;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;

import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.conta.ContaRN;
import br.edu.etep.pfc.lancamento.MovimentacaoRN;
import br.edu.etep.pfc.lancamento.Lancamento;
import br.edu.etep.pfc.lancamento.LancamentoRN;
import br.edu.etep.pfc.lancamento.ResumoFinanceiro;
import br.edu.etep.pfc.util.UtilException;
import br.edu.etep.pfc.web.filter.ContextoUtil;
import br.edu.etep.pfc.web.util.RelatorioUtil;

@ManagedBean(name = "lancamentoBean")
@RequestScoped
public class LancamentoBean {

	private List<Lancamento> lista;
	private static final int LINHAS_INICIO = 8;
	private List<Lancamento> listaAteHoje;
	private ResumoFinanceiro resumoAtual;
	private List<Lancamento> listaFuturos;
	private List<BigDecimal> saldos = new ArrayList<BigDecimal>();
	private BigDecimal saldoGeral;
	private Integer contaFormulario;
	private Conta contaConferida;
	private Date dataInicialRelatorio;
	private Date dataFinalRelatorio;

	private Lancamento editado = new Lancamento();
	private String tipo = "unico";
	private int quantidade = 2;
	private Integer destino;
	@ManagedProperty("#{filtroBean}")
	private FiltroBean filtro;
	@ManagedProperty("#{enviosBean}")
	private EnviosBean envios;
	private String chaveEnviada, proximaChave;

	public void setEnvios(EnviosBean valor) { envios = valor; }
	public void setOperacao(String chave) { chaveEnviada = chave; }
	public String getOperacao() {
		if (proximaChave == null) proximaChave = envios.emitir();
		return proximaChave;
	}

	private boolean primeiroEnvio() {
		return envios.consumir(chaveEnviada)
				|| ContextoUtil.aviso("Formulário já enviado ou expirado. Confira os lançamentos.");
	}


	public void setFiltro(FiltroBean filtro) { this.filtro = filtro; }
	public String getTipo() { return tipo; }
	public void setTipo(String tipo) { this.tipo = tipo; }
	public int getQuantidade() { return quantidade; }
	public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
	public Integer getDestino() { return destino; }
	public void setDestino(Integer destino) { this.destino = destino; }

	public void filtrar() {
		filtro.aplicar();
		lista = null;
		saldos.clear();
	}

	public void transferir() {
		if (!contaValida() || !primeiroEnvio()) return;
		try {
			new MovimentacaoRN().transferir(ContextoUtil.getContextoBean().getUsuarioLogado(),
					contaConferida, new ContaRN().carregar(destino), editado.getData(),
					editado.getValor(), editado.getDescricao());
		} catch (IllegalArgumentException e) {
			ContextoUtil.aviso(e.getMessage());
			return;
		}
		ContextoUtil.aviso("Transferência registrada nas duas contas.");
		novo();
		destino = null;
	}


	public LancamentoBean() {
		if (DataFinanceira.DEMONSTRACAO) {
			dataInicialRelatorio = java.sql.Date.valueOf(DataFinanceira.mes().atDay(1));
			dataFinalRelatorio = java.sql.Date.valueOf(DataFinanceira.mes().atEndOfMonth());
		}
		this.novo();
	}

	public void novo() {
		tipo = "unico";
		quantidade = 2;
		this.editado = new Lancamento();
		this.editado.setData(DataFinanceira.data());
	}

	public Integer getContaFormulario() {
		return ContextoUtil.getContextoBean().getCodigoContaAtiva();
	}

	public void setContaFormulario(Integer codigo) {
		contaFormulario = codigo;
	}

	private boolean contaValida() {
		contaConferida = ContextoUtil.getContextoBean().getContaAtiva();
		if (contaConferida == null || !contaConferida.getCodigoConta().equals(contaFormulario)) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("A conta mudou. Confira a conta ativa antes de continuar."));
			return false;
		}
		return true;
	}

	public void salvar() {
		if (!contaValida() || !primeiroEnvio()) return;
		ContextoBean contexto = ContextoUtil.getContextoBean();
		if (editado.getValor().signum() <= 0) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Informe um valor maior que zero."));
			return;
		}
		LancamentoRN rn = new LancamentoRN();
		Lancamento atual = editado;
		if (editado.getLancamento() != null) {
			atual = rn.carregar(editado.getLancamento());
			if (atual == null || atual.getTransferencia() != null || !atual.getConta().getCodigoConta().equals(contaFormulario)) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Lançamento indisponível nesta conta."));
				return;
			}
			if (atual.getVencimento() != null && !atual.isPendente() && editado.getData().after(DataFinanceira.data())) {
				ContextoUtil.aviso("A data de quitação não pode ser futura.");
				return;
			}
			atual.setData(editado.getData());
			atual.setCategoria(editado.getCategoria());
			atual.setValor(editado.getValor());
		}
		atual.setDescricao(editado.getDescricao().trim());
		atual.setUsuario(contexto.getUsuarioLogado());
		atual.setConta(contaConferida);
		if (atual.isPendente()) atual.setVencimento(atual.getData());
		if (atual.getLancamento() == null && !"unico".equals(tipo)) {
			if (atual.getDescricao().length() > 240) {
				ContextoUtil.aviso("Use até 240 caracteres na descrição da série.");
				return;
			}
			List<Lancamento> serie;
			try {
				serie = MovimentacaoRN.serie(atual, tipo, quantidade);
			} catch (IllegalArgumentException e) {
				ContextoUtil.aviso(e.getMessage());
				return;
			}
			for (Lancamento item : serie) rn.salvar(item);
			ContextoUtil.aviso(quantidade + " lançamentos registrados. A edição e a exclusão são individuais.");
		} else rn.salvar(atual);
		lista = null;
		saldos.clear();
		novo();
	}

	public void editar() {
		if (!ContextoUtil.mesmaLinha(editado.getLancamento())) novo();
	}

	public void excluir() {
		if (!contaValida() || !contaFormulario.equals(editado.getConta().getCodigoConta())
				|| !ContextoUtil.mesmaLinha(editado.getLancamento())) {
			novo();
			return;
		}
		new LancamentoRN().excluir(editado);
		lista = null;
		saldos.clear();
		novo();
	}

	public List<Lancamento> getLista() {
		if (this.lista == null) {
			ContextoBean contextoBean = ContextoUtil.getContextoBean();
			Conta conta = contextoBean.getContaAtiva();

			Calendar inicio = new GregorianCalendar();
			inicio.setTime(DataFinanceira.data());
			inicio.add(Calendar.MONTH, -1);
			Date de = filtro.isAtivo() ? filtro.getInicio() : inicio.getTime();
			Date ate = filtro.isAtivo() ? filtro.getFim() : null;
			if (de != null) inicio.setTime(de);
			inicio.add(Calendar.DAY_OF_MONTH, -1);
			LancamentoRN rn = new LancamentoRN();
			this.saldoGeral = de == null && conta != null
					? new BigDecimal(Float.toString(conta.getSaldoInicialConta())) : rn.saldo(conta, inicio.getTime());
			this.lista = new ArrayList<>();
			BigDecimal saldo = saldoGeral;
			// Uma linha oculta pelo filtro continua fazendo parte do saldo da conta.
			for (Lancamento l : rn.listar(conta, de, ate)) {
				if (!l.isPendente() && l.getValor() != null) saldo = saldo.add(l.getValorAssinado());
				if (filtro.aceita(l)) {
					lista.add(l);
					saldos.add(saldo);
				}
			}
		}
		return this.lista;
	}

	public ResumoFinanceiro getResumoAtual() {
		if (resumoAtual == null) {
			Conta conta = ContextoUtil.getContextoBean().getContaAtiva();
			LancamentoRN rn = new LancamentoRN();
			Date inicio = java.sql.Date.valueOf(DataFinanceira.mes().atDay(1));
			List<Lancamento> mes = rn.realizados(conta, inicio, DataFinanceira.data());
			resumoAtual = new ResumoFinanceiro(DataFinanceira.mes(), 1, rn.saldo(conta, DataFinanceira.data()), mes);
		}
		return resumoAtual;
	}

	public List<Lancamento> getListaAteHoje() {
		if (listaAteHoje == null)
			listaAteHoje = movimentosIniciais(false);
		return listaAteHoje;
	}

	public List<Lancamento> getListaFuturos() {
		if (listaFuturos == null)
			listaFuturos = movimentosIniciais(true);
		return listaFuturos;
	}

	private List<Lancamento> movimentosIniciais(boolean futuros) {
		Conta conta = ContextoUtil.getContextoBean().getContaAtiva();
		return new LancamentoRN().listarInicio(conta, DataFinanceira.data(), futuros, LINHAS_INICIO);
	}

	public BigDecimal getSaldoGeral() {
		return saldoGeral;
	}

	public void setSaldoGeral(BigDecimal saldo) {
		this.saldoGeral = saldo;
	}

	public void setLista(List<Lancamento> lista) {
		this.lista = lista;
	}

	public List<BigDecimal> getSaldos() {
		return saldos;
	}

	public void setSaldos(List<BigDecimal> saldos) {
		this.saldos = saldos;
	}

	public Lancamento getEditado() {
		return editado;
	}

	public void setEditado(Lancamento selecionado) {
		this.editado = selecionado;
	}

	public Date getDataInicialRelatorio() {
		return dataInicialRelatorio;
	}

	public void setDataInicialRelatorio(Date dataInicialRelatorio) {
		this.dataInicialRelatorio = dataInicialRelatorio;
	}

	public Date getDataFinalRelatorio() {
		return dataFinalRelatorio;
	}

	public void setDataFinalRelatorio(Date dataFinalRelatorio) {
		this.dataFinalRelatorio = dataFinalRelatorio;
	}

	private String modelo = "extrato";
	public String getModelo() { return modelo; }
	public void setModelo(String modelo) { this.modelo = modelo; }

	public void imprimir(int formato) {
		if (!contaValida()) return;
		FacesContext context = FacesContext.getCurrentInstance();
		ContextoBean contextoBean = ContextoUtil.getContextoBean();
		String usuario = contextoBean.getUsuarioLogado().getLoginUsuario();
		String nomeRelatorioJasper = modelo;
		String nomeRelatorioSaida = usuario + "_" + modelo;
		LancamentoRN lancamentoRN = new LancamentoRN();
		if (dataInicialRelatorio.after(dataFinalRelatorio)) {
			context.addMessage(null, new FacesMessage("A data inicial deve ser anterior ou igual à data final."));
			return;
		}
		GregorianCalendar calendario = new GregorianCalendar();
		calendario.setTime(this.getDataInicialRelatorio());
		calendario.add(Calendar.DAY_OF_MONTH, -1);
		Date dataSaldo = new Date(calendario.getTimeInMillis());
		RelatorioUtil relatorioUtil = new RelatorioUtil();

		HashMap<String, Object> parametrosRelatorio = new HashMap<>();
		parametrosRelatorio.put("codigoUsuario", contextoBean.getUsuarioLogado().getCodigoUsuario());
		parametrosRelatorio.put("numeroConta", contaConferida.getCodigoConta());
		parametrosRelatorio.put("dataInicial", this.getDataInicialRelatorio());
		parametrosRelatorio.put("dataFinal", this.getDataFinalRelatorio());
		parametrosRelatorio.put("saldoAnterior", lancamentoRN.saldo(contaConferida, dataSaldo));

		try {
			relatorioUtil.enviar(parametrosRelatorio, nomeRelatorioJasper, nomeRelatorioSaida, formato);
		} catch (UtilException e) {
			context.addMessage(null, new FacesMessage(e.getMessage()));
		}
	}
}
