/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.usuario;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.NaturalId;

@Entity
public class Usuario implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue
	private Integer codigoUsuario;
	private String nomeUsuario;
	private String emailUsuario;
	@NaturalId
	private String loginUsuario;
	private String senhaUsuario;
	private Integer versaoSenha;
	private String chaveRecuperacao;
	private Date validadeChave;

	public int getVersaoSenha() { return versaoSenha == null ? 0 : versaoSenha; }

	public void trocarSenha(String novaSenha) {
		senhaUsuario = Senhas.proteger(novaSenha);
		versaoSenha = getVersaoSenha() + 1;
		recuperacao(null, null);
	}

	public void recuperacao(String chave, Date validade) {
		chaveRecuperacao = chave;
		validadeChave = validade;
	}

	private Date nascimentoUsuario;
	private String celularUsuario;
	private boolean ativoUsuario;

	@ElementCollection(targetClass = String.class)
	@JoinTable (name="usuario_permissao", uniqueConstraints = {@UniqueConstraint(columnNames = {"usuario", "permissao"})}, joinColumns = @JoinColumn(name = "usuario"))
	@Column(name = "permissao", length=50)
	private Set<String> permissao = new HashSet<String>();

	public Integer getCodigoUsuario() {
		return codigoUsuario;
	}

	public void setCodigoUsuario(Integer codigoUsuario) {
		this.codigoUsuario = codigoUsuario;
	}

	public String getNomeUsuario() {
		return nomeUsuario;
	}

	public void setNomeUsuario(String nomeUsuario) {
		this.nomeUsuario = nomeUsuario;
	}

	public String getEmailUsuario() {
		return emailUsuario;
	}

	public void setEmailUsuario(String emailUsuario) {
		this.emailUsuario = emailUsuario;
	}

	public String getLoginUsuario() {
		return loginUsuario;
	}

	public void setLoginUsuario(String loginUsuario) {
		this.loginUsuario = loginUsuario;
	}

	public String getSenhaUsuario() {
		return senhaUsuario;
	}

	public void setSenhaUsuario(String senhaUsuario) {
		this.senhaUsuario = senhaUsuario;
	}

	public Date getNascimentoUsuario() {
		return nascimentoUsuario;
	}

	public void setNascimentoUsuario(Date nascimentoUsuario) {
		this.nascimentoUsuario = nascimentoUsuario;
	}

	public String getCelularUsuario() {
		return celularUsuario;
	}

	public void setCelularUsuario(String celularUsuario) {
		this.celularUsuario = celularUsuario;
	}

	public boolean isAtivoUsuario() {
		return ativoUsuario;
	}

	public void setAtivoUsuario(boolean ativoUsuario) {
		this.ativoUsuario = ativoUsuario;
	}

	public Set<String> getPermissao() {
		return permissao;
	}

	public void setPermissao(Set<String> permissao) {
		this.permissao = permissao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (ativoUsuario ? 1231 : 1237);
		result = prime * result
				+ ((celularUsuario == null) ? 0 : celularUsuario.hashCode());
		result = prime * result
				+ ((codigoUsuario == null) ? 0 : codigoUsuario.hashCode());
		result = prime * result
				+ ((emailUsuario == null) ? 0 : emailUsuario.hashCode());
		result = prime * result
				+ ((loginUsuario == null) ? 0 : loginUsuario.hashCode());
		result = prime
				* result
				+ ((nascimentoUsuario == null) ? 0 : nascimentoUsuario
						.hashCode());
		result = prime * result
				+ ((nomeUsuario == null) ? 0 : nomeUsuario.hashCode());
		result = prime
				* result
				+ ((permissao == null) ? 0 : permissao.hashCode());
		result = prime * result
				+ ((senhaUsuario == null) ? 0 : senhaUsuario.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Usuario other = (Usuario) obj;
		if (ativoUsuario != other.ativoUsuario)
			return false;
		if (celularUsuario == null) {
			if (other.celularUsuario != null)
				return false;
		} else if (!celularUsuario.equals(other.celularUsuario))
			return false;
		if (codigoUsuario == null) {
			if (other.codigoUsuario != null)
				return false;
		} else if (!codigoUsuario.equals(other.codigoUsuario))
			return false;
		if (emailUsuario == null) {
			if (other.emailUsuario != null)
				return false;
		} else if (!emailUsuario.equals(other.emailUsuario))
			return false;
		if (loginUsuario == null) {
			if (other.loginUsuario != null)
				return false;
		} else if (!loginUsuario.equals(other.loginUsuario))
			return false;
		if (nascimentoUsuario == null) {
			if (other.nascimentoUsuario != null)
				return false;
		} else if (!nascimentoUsuario.equals(other.nascimentoUsuario))
			return false;
		if (nomeUsuario == null) {
			if (other.nomeUsuario != null)
				return false;
		} else if (!nomeUsuario.equals(other.nomeUsuario))
			return false;
		if (permissao == null) {
			if (other.permissao != null)
				return false;
		} else if (!permissao.equals(other.permissao))
			return false;
		if (senhaUsuario == null) {
			if (other.senhaUsuario != null)
				return false;
		} else if (!senhaUsuario.equals(other.senhaUsuario))
			return false;
		return true;
	}

}
