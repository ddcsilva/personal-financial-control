/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.web;

import java.util.List;
import java.util.Set;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;

import br.edu.etep.pfc.planejamento.PlanejamentoRN;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.conta.ContaRN;
import br.edu.etep.pfc.lancamento.LancamentoRN;
import br.edu.etep.pfc.usuario.Senhas;
import br.edu.etep.pfc.usuario.Usuario;
import br.edu.etep.pfc.usuario.UsuarioRN;
import br.edu.etep.pfc.util.RNException;
import br.edu.etep.pfc.web.filter.ContextoUtil;

@ManagedBean(name = "usuarioBean")
@RequestScoped
public class UsuarioBean {

	private Usuario usuario = new Usuario();
	private String confirmarSenha;
	private List<Usuario> lista;
	private Conta conta = new Conta();

	public String novo() {
		this.usuario = new Usuario();
		this.usuario.setAtivoUsuario(true);
		return "/publico/usuario";
	}

	public String editar() {
		if (!ContextoUtil.mesmaLinha(usuario.getCodigoUsuario())) return null;
		return "/publico/usuario";
	}

	private String aviso(String texto) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(texto));
		return null;
	}

	public String salvar() {
		FacesContext context = FacesContext.getCurrentInstance();
		UsuarioRN rn = new UsuarioRN();
		String senha = usuario.getSenhaUsuario();
		boolean novo = usuario.getCodigoUsuario() == null;
		if (!novo && !context.getExternalContext().isUserInRole("ROLE_ADMINISTRADOR")) {
			return aviso("Apenas um administrador pode editar usuários.");
		}
		if (senha == null) senha = "";
		if (!senha.equals(confirmarSenha == null ? "" : confirmarSenha)) {
			return aviso("A senha não foi confirmada corretamente.");
		}
		if ((novo || !senha.isEmpty()) && !Senhas.aceita(senha)) {
			return aviso("Informe uma senha de até 72 bytes, sem usar apenas espaços.");
		}
		if (!novo) {
			Usuario atual = rn.carregar(usuario.getCodigoUsuario());
			if (atual == null) return aviso("Usuário não encontrado.");
			atual.setNomeUsuario(usuario.getNomeUsuario());
			atual.setNascimentoUsuario(usuario.getNascimentoUsuario());
			atual.setCelularUsuario(usuario.getCelularUsuario());
			if (!usuario.getEmailUsuario().equals(atual.getEmailUsuario())) atual.recuperacao(null, null);
			atual.setEmailUsuario(usuario.getEmailUsuario());
			if (!senha.isEmpty()) atual.trocarSenha(senha);
			rn.salvar(atual);
			return "/admin/principal";
		}

		if (senha.isEmpty() || conta.getDescricaoConta() == null) {
			return aviso("Preencha a senha e a conta inicial.");
		}
		usuario.setAtivoUsuario(true);
		if (rn.buscaPorLogin(usuario.getLoginUsuario()) != null || !rn.salvar(usuario)) {
			return aviso("Este login já está em uso. Escolha outro.");
		}
		conta.setUsuario(usuario);
		conta.setFavoritaConta(true);
		new ContaRN().salvar(conta);
		try {
			rn.enviarEmailPosCadastramento(usuario);
		} catch (RNException e) {
			aviso("Cadastro salvo. Não foi possível enviar o e-mail de boas-vindas.");
		}
		return "usuarioSucesso";
	}

	private boolean proprioUsuario(Usuario alvo) {
		return alvo.getLoginUsuario().equals(FacesContext.getCurrentInstance().getExternalContext().getRemoteUser());
	}

	public String excluir() {
		if (!ContextoUtil.mesmaLinha(usuario.getCodigoUsuario())) return null;
		if (proprioUsuario(usuario)) return aviso("Não é possível excluir o próprio usuário.");
		if (new PlanejamentoRN().temOrcamento(usuario)) return aviso("O usuário possui orçamentos.");
		if (new LancamentoRN().temLancamentos(usuario)) {
			return aviso("Este usuário possui lançamentos e não pode ser excluído.");
		}
		new UsuarioRN().excluir(usuario);
		lista = null;
		return null;
	}

	public String ativar() {
		if (!ContextoUtil.mesmaLinha(usuario.getCodigoUsuario())) return null;
		if (proprioUsuario(usuario)) return aviso("Não é possível desativar o próprio usuário.");
		usuario.recuperacao(null, null);
		usuario.setAtivoUsuario(!usuario.isAtivoUsuario());
		new UsuarioRN().salvar(usuario);
		return null;
	}

	public String atribuiPermissao(Usuario usuario, String permissao) {
		if (!ContextoUtil.mesmaLinha(usuario.getCodigoUsuario())) return null;
		if (proprioUsuario(usuario)) return aviso("Não é possível remover sua própria permissão.");
		Set<String> permissoes = usuario.getPermissao();
		if (permissoes.contains(permissao)) {
			permissoes.remove(permissao);
		} else {
			permissoes.add(permissao);
		}
		return null;
	}


	public List<Usuario> getLista() {
		if (this.lista == null) {
			UsuarioRN usuarioRN = new UsuarioRN();
			this.lista = usuarioRN.listar();
		}
		return this.lista;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getConfirmarSenha() {
		return confirmarSenha;
	}

	public void setConfirmarSenha(String confirmarSenha) {
		this.confirmarSenha = confirmarSenha;
	}

	public Conta getConta() {
		return conta;
	}

	public void setConta(Conta conta) {
		this.conta = conta;
	}

}
