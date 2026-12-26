/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.lancamento;

import java.util.Map;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.usuario.Usuario;

public interface LancamentoDAO {

	public void salvar(Lancamento lancamento);

	public void excluir(Lancamento lancamento);

	public Lancamento carregar(Integer lancamento);

	public List<Lancamento> listar(Conta conta, Date dataInicio, Date dataFim);

	public BigDecimal saldo(Conta conta, Date data, boolean incluirPendentes);

	public void excluirTransferencia(Conta conta, String transferencia);

	public Map<Integer, BigDecimal> movimentos(Usuario usuario, Date data);

	public boolean temLancamentos(Conta conta);

	public boolean temLancamentos(Categoria categoria);

	public boolean temLancamentos(Usuario usuario);

	List<Lancamento> listarInicio(Conta conta, Date hoje, boolean futuros, int limite);
}
