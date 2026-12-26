/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.conta;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.hibernate.criterion.Order;

import br.edu.etep.pfc.usuario.Usuario;

public class ContaDAOHibernate implements ContaDAO {
	private Session session;

	public void setSession(Session session) {
		this.session = session;
	}

	@Override
	public void salvar(Conta conta) {
		this.session.saveOrUpdate(conta);
	}

	@Override
	public void excluir(Conta conta) {
		conta = (Conta) this.carregar(conta.getCodigoConta());
		this.session.delete(conta);
		this.session.flush();
		this.session.clear();
	}

	@Override
	public Conta carregar(Integer conta) {
		return (Conta) this.session.get(Conta.class, conta);
	}

	@SuppressWarnings("unchecked")
	public List<Conta> listar(Usuario usuario) {
		Criteria criteria = this.session.createCriteria(Conta.class);
		criteria.add(Restrictions.eq("usuario", usuario)); // Listar conta do usuário logado
		return criteria.addOrder(Order.asc("codigoConta")).list();
	}

	@Override
	public Conta buscarFavorita(Usuario usuario) {
		Criteria criteria = this.session.createCriteria(Conta.class);
		criteria.add(Restrictions.eq("usuario", usuario));
		criteria.add(Restrictions.eq("favoritaConta", true));
		return (Conta) criteria.uniqueResult();
	}

}
