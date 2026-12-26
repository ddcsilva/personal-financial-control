package br.edu.etep.pfc.planejamento;

import br.edu.etep.pfc.util.DataFinanceira;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Query;
import org.hibernate.Session;

import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.lancamento.Lancamento;
import br.edu.etep.pfc.lancamento.LancamentoRN;
import br.edu.etep.pfc.usuario.Usuario;
import br.edu.etep.pfc.util.HibernateUtil;

public class PlanejamentoRN {
	private final Session session = HibernateUtil.getSessionFactory().getCurrentSession();

	// O resumo inicial precisa apenas das contagens, sem carregar a agenda inteira.
	public long[] pendencias(Conta conta) {
		if (conta == null) return new long[2];
		Object[] totais = (Object[]) session.createSQLQuery(
				"select count(*), count(case when vencimento < :hoje then 1 end) "
				+ "from lancamento where conta = :conta and pendente = 1")
				.setDate("hoje", DataFinanceira.data())
				.setInteger("conta", conta.getCodigoConta()).uniqueResult();
		return new long[] { ((Number) totais[0]).longValue(), ((Number) totais[1]).longValue() };
	}

	private boolean existe(String condicao, Object entidade) {
		return !session.createQuery("select o.codigo from Orcamento o where " + condicao)
				.setEntity("alvo", entidade).setMaxResults(1).list().isEmpty();
	}

	public boolean temOrcamento(Conta c) { return existe("o.conta = :alvo", c); }
	public boolean temOrcamento(Usuario u) { return existe("o.conta.usuario = :alvo", u); }
	public boolean temOrcamento(Categoria c) {
		if (existe("o.categoria = :alvo", c)) return true;
		for (Categoria filha : c.getFilhos()) if (temOrcamento(filha)) return true;
		return false;
	}

	private Query orcamentos(Conta conta, YearMonth mes, String condicao) {
		return session.createQuery("from Orcamento o where o.conta=:conta and o.mes=:mes " + condicao)
				.setEntity("conta", conta).setDate("mes", Date.valueOf(mes.atDay(1)));
	}

	public void salvar(Conta conta, YearMonth mes, Integer codigo, BigDecimal limite) {
		Categoria c = (Categoria) session.get(Categoria.class, codigo);
		if (c == null || c.getFator() >= 0 || !c.getUsuario().getCodigoUsuario().equals(conta.getUsuario().getCodigoUsuario()))
			throw new IllegalArgumentException("Escolha uma categoria de despesa.");
		if (limite.signum() <= 0) throw new IllegalArgumentException("Informe um limite maior que zero.");
		Orcamento o = (Orcamento) orcamentos(conta, mes, "and o.categoria=:categoria")
				.setEntity("categoria", c).uniqueResult();
		if (o == null) o = new Orcamento(conta, c, Date.valueOf(mes.atDay(1)));
		o.setPlanejado(limite);
		session.saveOrUpdate(o);
	}

	public boolean remover(Conta conta, YearMonth mes, int codigo) {
		Orcamento o = (Orcamento) orcamentos(conta, mes, "and o.codigo=:codigo")
				.setInteger("codigo", codigo).uniqueResult();
		if (o == null) return false;
		session.delete(o);
		return true;
	}

	@SuppressWarnings("unchecked")
	public List<Orcamento> listar(Conta conta, YearMonth mes) {
		List<Orcamento> lista = orcamentos(conta, mes, "order by o.categoria.descricao").list();
		if (lista.isEmpty() || mes.isAfter(DataFinanceira.mes())) return lista;
		Map<Integer, BigDecimal> gastos = new HashMap<>();
		LocalDate fim = mes.equals(DataFinanceira.mes()) ? DataFinanceira.hoje() : mes.atEndOfMonth();
		for (Lancamento l : new LancamentoRN().listar(conta, Date.valueOf(mes.atDay(1)), Date.valueOf(fim))) {
			if (!l.isPendente() && !l.isReceita() && l.getTransferencia() == null) {
				Integer id = l.getCategoria().getCodigo();
				gastos.put(id, gastos.getOrDefault(id, BigDecimal.ZERO).add(l.getValor()));
			}
		}
		for (Orcamento o : lista) o.setRealizado(gastos.getOrDefault(o.getCategoria().getCodigo(), BigDecimal.ZERO));
		return lista;
	}

	@SuppressWarnings("unchecked")
	public List<Lancamento> agenda(Conta conta, YearMonth mes, boolean emAberto) {
		Query q = session.createQuery("from Lancamento l where l.conta=:conta and " +
				(emAberto ? "l.pendente=true" : "coalesce(l.vencimento,l.data) between :inicio and :fim")
				+ " order by coalesce(l.vencimento,l.data), l.lancamento");
		if (!emAberto) q.setDate("inicio", Date.valueOf(mes.atDay(1))).setDate("fim", Date.valueOf(mes.atEndOfMonth()));
		return q.setEntity("conta", conta).list();
	}

	public void alterarBaixa(Conta conta, Integer codigo, boolean quitar, java.util.Date data) {
		Lancamento l = (Lancamento) session.get(Lancamento.class, codigo);
		if (l == null || !l.getConta().getCodigoConta().equals(conta.getCodigoConta())
				|| l.getVencimento() == null || l.isPendente() != quitar)
			throw new IllegalArgumentException("O lançamento mudou. Confira a agenda.");
		if (quitar && (data == null || data.after(DataFinanceira.data())))
			throw new IllegalArgumentException("Informe uma data de quitação até hoje.");
		l.setPendente(!quitar);
		l.setData(quitar ? data : l.getVencimento());
	}
}
