/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.usuario;

import java.util.List;

import br.edu.etep.pfc.categoria.CategoriaRN;
import br.edu.etep.pfc.conta.ContaRN;
import br.edu.etep.pfc.util.DAOFactory;
import br.edu.etep.pfc.util.RNException;
import br.edu.etep.pfc.util.UtilException;
import br.edu.etep.pfc.web.util.EmailUtil;

public class UsuarioRN {

	private UsuarioDAO usuarioDAO;

	public UsuarioRN() {
		this.usuarioDAO = DAOFactory.criarUsuarioDAO();
	}

	public Usuario carregar(Integer codigo) {
		return this.usuarioDAO.carregar(codigo);
	}

	public Usuario buscaPorLogin(String login) {
		return this.usuarioDAO.buscarPorLogin(login);
	}

	public boolean salvar(Usuario usuario) {
		Integer codigo = usuario.getCodigoUsuario();
		if (codigo == null || codigo == 0) {
			usuario.trocarSenha(usuario.getSenhaUsuario());
			usuario.getPermissao().add("ROLE_USUARIO");
			if (!this.usuarioDAO.salvar(usuario)) return false;

			CategoriaRN categoriaRN = new CategoriaRN();
			categoriaRN.salvaEstruturaPadrao(usuario);
		} else {
			this.usuarioDAO.atualizar(usuario);
		}
		return true;
	}

	public void excluir(Usuario usuario) {
		CategoriaRN categoriaRN = new CategoriaRN();
		ContaRN contaRN = new ContaRN();
		categoriaRN.excluir(usuario);
		contaRN.excluir(usuario);

		this.usuarioDAO.excluir(usuario);

	}

	public List<Usuario> listar() {
		return this.usuarioDAO.listar();
	}

	public void enviarEmailPosCadastramento(Usuario usuario) throws RNException {
		String titulo = "Bem-vindo ao PFC";
		String mensagem = "Seja bem-vindo ao PFC! Seu login é " + usuario.getLoginUsuario() + ".";
		try {
			EmailUtil emailUtil = new EmailUtil();
			emailUtil.enviarEmail(null, usuario.getEmailUsuario(), titulo, mensagem);
		} catch (UtilException e) {
			throw new RNException(e);
		}
	}

}
