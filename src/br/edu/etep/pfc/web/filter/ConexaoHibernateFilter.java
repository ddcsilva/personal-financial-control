/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.web.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import br.edu.etep.pfc.util.DataFinanceira;
import br.edu.etep.pfc.util.Demonstracao;
import br.edu.etep.pfc.usuario.Senhas;
import br.edu.etep.pfc.usuario.Usuario;
import br.edu.etep.pfc.usuario.UsuarioRN;
import br.edu.etep.pfc.util.HibernateUtil;

public class ConexaoHibernateFilter implements Filter {

	private SessionFactory	sessionFactory;

	public void init(FilterConfig config) throws ServletException {
		this.sessionFactory = HibernateUtil.getSessionFactory();
		Senhas.migrar(sessionFactory);
		if (DataFinanceira.DEMONSTRACAO) Demonstracao.iniciar(sessionFactory);
	}

	public void destroy() {}

	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain) throws ServletException {

		Transaction tx = sessionFactory.getCurrentSession().beginTransaction();
		try {
			HttpServletRequest request = (HttpServletRequest) servletRequest;
			if (request.getRemoteUser() != null && !request.getServletPath().startsWith("/javax.faces.resource/")) {
				Usuario usuario = new UsuarioRN().buscaPorLogin(request.getRemoteUser());
				Integer versao = (Integer) request.getSession().getAttribute("versaoSenha");
				if (usuario == null || !usuario.isAtivoUsuario()
						|| (versao != null && versao != usuario.getVersaoSenha())
						|| (request.isUserInRole("ROLE_ADMINISTRADOR") && !usuario.getPermissao().contains("ROLE_ADMINISTRADOR"))) {
					((HttpServletResponse) servletResponse).sendRedirect(request.getContextPath() + "/j_spring_security_logout");
					tx.commit();
					return;
				}
				request.getSession().setAttribute("versaoSenha", usuario.getVersaoSenha());
				request.setAttribute("usuarioPFC", usuario);
			}
			chain.doFilter(servletRequest, servletResponse);
			// O contexto "thread" do Hibernate fecha a sessão ao terminar a transação.
			if (tx.isActive()) tx.commit();
		} catch (Throwable ex) {
			if (tx.isActive()) tx.rollback();
			throw new ServletException(ex);
		}
	}
}
