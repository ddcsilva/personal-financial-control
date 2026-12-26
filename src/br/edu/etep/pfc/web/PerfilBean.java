package br.edu.etep.pfc.web;

import java.util.Date;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;

import br.edu.etep.pfc.usuario.RecuperacaoRN;
import br.edu.etep.pfc.usuario.Senhas;
import br.edu.etep.pfc.usuario.Usuario;
import br.edu.etep.pfc.util.UtilException;
import br.edu.etep.pfc.web.filter.ContextoUtil;

@ManagedBean
@RequestScoped
public class PerfilBean {
	private String login, email, nome, celular, atual, senha, confirmar, chave;
	private Date nascimento;
	private boolean concluido;

	public PerfilBean() {
		Usuario u = ContextoUtil.getContextoBean().getUsuarioLogado();
		if (u != null) {
			login = u.getLoginUsuario();
			nome = u.getNomeUsuario();
			email = u.getEmailUsuario();
			celular = u.getCelularUsuario();
			nascimento = u.getNascimentoUsuario();
		}
		chave = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("chave");
	}

	private boolean senhaValida() {
		if (!Senhas.aceita(senha)) return ContextoUtil.aviso("Informe uma senha válida de até 72 bytes.");
		if (!senha.equals(confirmar)) return ContextoUtil.aviso("A senha não foi confirmada corretamente.");
		return true;
	}

	public void salvar() {
		Usuario u = ContextoUtil.getContextoBean().getUsuarioLogado();
		if (!new Senhas().isPasswordValid(u.getSenhaUsuario(), atual, null)) {
			ContextoUtil.aviso("Senha atual incorreta.");
			return;
		}
		if (!(vazio(senha) && vazio(confirmar))) {
			if (!senhaValida()) return;
			u.trocarSenha(senha);
			FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("versaoSenha", u.getVersaoSenha());
		}
		if (!email.equals(u.getEmailUsuario())) u.recuperacao(null, null);
		u.setNomeUsuario(nome.trim());
		u.setCelularUsuario(celular);
		u.setNascimentoUsuario(nascimento);
		u.setEmailUsuario(email);
		ContextoUtil.aviso("Perfil atualizado.");
	}

	private boolean vazio(String texto) { return texto == null || texto.isEmpty(); }

	public void solicitar() {
		try {
			new RecuperacaoRN().solicitar(login, email);
		} catch (UtilException e) {
			FacesContext.getCurrentInstance().getExternalContext().log("Falha no envio da recuperação de senha.");
		}
		ContextoUtil.aviso("Se os dados conferirem, você receberá um link válido por 30 minutos.");
	}

	public void redefinir() {
		if (!senhaValida()) return;
		concluido = new RecuperacaoRN().redefinir(chave, senha);
		ContextoUtil.aviso(concluido ? "Senha atualizada. Entre com a nova senha." : "Link inválido ou expirado. Solicite outro link.");
	}

	public boolean isConcluido() { return concluido; }
	public String getLogin() { return login; }
	public void setLogin(String valor) { login = valor; }
	public String getEmail() { return email; }
	public void setEmail(String valor) { email = valor; }
	public String getNome() { return nome; }
	public void setNome(String valor) { nome = valor; }
	public String getCelular() { return celular; }
	public void setCelular(String valor) { celular = valor; }
	public String getAtual() { return atual; }
	public void setAtual(String valor) { atual = valor; }
	public String getSenha() { return senha; }
	public void setSenha(String valor) { senha = valor; }
	public String getConfirmar() { return confirmar; }
	public void setConfirmar(String valor) { confirmar = valor; }
	public String getChave() { return chave; }
	public void setChave(String valor) { chave = valor; }
	public Date getNascimento() { return nascimento; }
	public void setNascimento(Date valor) { nascimento = valor; }
}
