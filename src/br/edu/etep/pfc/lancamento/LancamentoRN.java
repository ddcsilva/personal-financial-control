/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.lancamento;

import java.util.ArrayList;
import java.util.Map;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.usuario.Usuario;
import br.edu.etep.pfc.util.DAOFactory;

public class LancamentoRN {

	private LancamentoDAO	lancamentoDAO;

	public LancamentoRN() {
		this.lancamentoDAO = DAOFactory.criarLancamentoDAO();
	}

	public void salvar(Lancamento lancamento) {
		this.lancamentoDAO.salvar(lancamento);
	}

	public void excluir(Lancamento lancamento) {
		if (lancamento.getTransferencia() == null) lancamentoDAO.excluir(lancamento);
		else lancamentoDAO.excluirTransferencia(lancamento.getConta(), lancamento.getTransferencia());
	}

	public Lancamento carregar(Integer lancamento) {
		return this.lancamentoDAO.carregar(lancamento);
	}

	public BigDecimal saldo(Conta conta, Date data) {
		return saldo(conta, data, false);
	}

	public Map<Integer, BigDecimal> movimentos(Usuario usuario, Date data) {
		return lancamentoDAO.movimentos(usuario, data);
	}

	public BigDecimal saldo(Conta conta, Date data, boolean incluirPendentes) {
		if (conta == null) return BigDecimal.ZERO;
		BigDecimal inicial = new BigDecimal(Float.toString(conta.getSaldoInicialConta()));
		return inicial.add(lancamentoDAO.saldo(conta, data, incluirPendentes));
	}

	public List<Lancamento> listar(Conta conta, Date dataInicio, Date dataFim) {
		if (conta == null) return Collections.emptyList();
		return this.lancamentoDAO.listar(conta, dataInicio, dataFim);
	}

	public List<Lancamento> realizados(Conta conta, Date inicio, Date fim) {
		List<Lancamento> pagos = new ArrayList<>();
		for (Lancamento l : listar(conta, inicio, fim)) {
			if (!l.isPendente()) pagos.add(l);
		}
		return pagos;
	}

	public boolean temLancamentos(Conta conta) {
		return lancamentoDAO.temLancamentos(conta);
	}

	public boolean temLancamentos(Categoria categoria) {
		return lancamentoDAO.temLancamentos(categoria);
	}

	public boolean temLancamentos(Usuario usuario) {
		return lancamentoDAO.temLancamentos(usuario);
	}

	public List<Lancamento> listarInicio(Conta conta, Date hoje, boolean futuros, int limite) {
		if (conta == null) return Collections.emptyList();
		return lancamentoDAO.listarInicio(conta, hoje, futuros, limite);
	}
}
