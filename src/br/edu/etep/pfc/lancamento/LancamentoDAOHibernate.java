/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.lancamento;

import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.usuario.Usuario;

public class LancamentoDAOHibernate implements LancamentoDAO {

	private Session session;

	public void setSession(Session session) {
		this.session = session;
	}

	public void salvar(Lancamento lancamento) {
		this.session.saveOrUpdate(lancamento);
	}

	public void excluir(Lancamento lancamento) {
		this.session.delete(lancamento);
	}

	public Lancamento carregar(Integer lancamento) {
		return (Lancamento) this.session.get(Lancamento.class, lancamento);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Lancamento> listar(Conta conta, Date dataInicio, Date dataFim) {
		Criteria criteria = this.session.createCriteria(Lancamento.class);

		if (dataInicio != null && dataFim != null) {
			criteria.add(Restrictions.between("data", dataInicio, dataFim));
		} else if (dataInicio != null) {
			criteria.add(Restrictions.ge("data", dataInicio));
		} else if (dataFim != null) {
			criteria.add(Restrictions.le("data", dataFim));
		}

		criteria.add(Restrictions.eq("conta", conta));
		criteria.addOrder(Order.asc("data")).addOrder(Order.asc("lancamento"));
		return criteria.list();
	}

	public void excluirTransferencia(Conta conta, String transferencia) {
		int afetados = session.createQuery("delete Lancamento where usuario = :usuario and transferencia = :par")
				.setEntity("usuario", conta.getUsuario()).setString("par", transferencia).executeUpdate();
		if (afetados != 2) throw new IllegalStateException("Transferência incompleta.");
	}

	@SuppressWarnings("unchecked")
	public Map<Integer, BigDecimal> movimentos(Usuario usuario, Date data) {
		SQLQuery q = session.createSQLQuery("select l.conta, sum(l.valor*c.fator) from lancamento l "
				+ "join categoria c on l.categoria=c.codigo where l.usuario=:usuario "
				+ "and l.data<=:data and coalesce(l.pendente,0)=0 group by l.conta");
		q.setInteger("usuario", usuario.getCodigoUsuario());
		q.setDate("data", data);
		Map<Integer, BigDecimal> totais = new HashMap<>();
		for (Object[] linha : (List<Object[]>) q.list()) totais.put((Integer) linha[0], (BigDecimal) linha[1]);
		return totais;
	}

	public BigDecimal saldo(Conta conta, Date data, boolean incluirPendentes) {

		if (data == null) {
			throw new IllegalArgumentException(
					"Informe a data do saldo.");
		}

		StringBuffer sql = new StringBuffer();
		sql.append("select sum(l.valor * c.fator)");
		sql.append("  from LANCAMENTO l,");
		sql.append("	   CATEGORIA c");
		sql.append(" where l.categoria = c.codigo");
		sql.append("   and l.conta = :conta");
		sql.append("   and l.data <= :data");

		if (!incluirPendentes) sql.append(" and coalesce(l.pendente,0)=0");
		SQLQuery query = this.session.createSQLQuery(sql.toString());

		query.setParameter("conta", conta.getCodigoConta());
		query.setParameter("data", data);

		BigDecimal saldo = (BigDecimal) query.uniqueResult();

		return saldo == null ? BigDecimal.ZERO : saldo;
	}

	public boolean temLancamentos(Conta conta) {
		return !session.createCriteria(Lancamento.class)
				.add(Restrictions.eq("conta", conta)).setMaxResults(1).list().isEmpty();
	}

	public boolean temLancamentos(Categoria categoria) {
		return !session.createCriteria(Lancamento.class)
				.add(Restrictions.eq("categoria", categoria)).setMaxResults(1).list().isEmpty();
	}

	public boolean temLancamentos(Usuario usuario) {
		return !session.createCriteria(Lancamento.class)
				.add(Restrictions.eq("usuario", usuario)).setMaxResults(1).list().isEmpty();
	}

	@SuppressWarnings("unchecked")
	public List<Lancamento> listarInicio(Conta conta, Date hoje, boolean futuros, int limite) {
		Criteria consulta = session.createCriteria(Lancamento.class)
				.add(Restrictions.eq("conta", conta)).setMaxResults(limite);
		if (futuros) {
			return consulta.add(Restrictions.gt("data", hoje))
					.addOrder(Order.asc("data")).addOrder(Order.asc("lancamento")).list();
		}
		List<Lancamento> recentes = consulta.add(Restrictions.le("data", hoje))
				.add(Restrictions.or(Restrictions.isNull("pendente"), Restrictions.eq("pendente", false)))
				.addOrder(Order.desc("data")).addOrder(Order.desc("lancamento")).list();
		java.util.Collections.reverse(recentes);
		return recentes;
	}
}
