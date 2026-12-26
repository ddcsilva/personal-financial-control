/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.conta;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import br.edu.etep.pfc.usuario.Usuario;

@Entity
public class Conta implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue
	private Integer codigoConta = -1;
	@ManyToOne
	@OnDelete(action = OnDeleteAction.CASCADE)
	@JoinColumn(name = "codigoUsuario", nullable = false)
	private Usuario usuario;
	private String descricaoConta;
	private Date dataCadastroConta;
	private float saldoInicialConta;
	private boolean favoritaConta;

	public Integer getCodigoConta() {
		return codigoConta;
	}

	public void setCodigoConta(Integer codigoConta) {
		this.codigoConta = codigoConta;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getDescricaoConta() {
		return descricaoConta;
	}

	public void setDescricaoConta(String descricaoConta) {
		this.descricaoConta = descricaoConta;
	}

	public Date getDataCadastroConta() {
		return dataCadastroConta;
	}

	public void setDataCadastroConta(Date dataCadastroConta) {
		this.dataCadastroConta = dataCadastroConta;
	}

	public float getSaldoInicialConta() {
		return saldoInicialConta;
	}

	public void setSaldoInicialConta(float saldoInicialConta) {
		this.saldoInicialConta = saldoInicialConta;
	}

	public boolean isFavoritaConta() {
		return favoritaConta;
	}

	public void setFavoritaConta(boolean favoritaConta) {
		this.favoritaConta = favoritaConta;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((codigoConta == null) ? 0 : codigoConta.hashCode());
		result = prime
				* result
				+ ((dataCadastroConta == null) ? 0 : dataCadastroConta
						.hashCode());
		result = prime * result
				+ ((descricaoConta == null) ? 0 : descricaoConta.hashCode());
		result = prime * result + (favoritaConta ? 1231 : 1237);
		result = prime * result + Float.floatToIntBits(saldoInicialConta);
		result = prime * result + ((usuario == null) ? 0 : usuario.hashCode());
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
		Conta other = (Conta) obj;
		if (codigoConta == null) {
			if (other.codigoConta != null)
				return false;
		} else if (!codigoConta.equals(other.codigoConta))
			return false;
		if (dataCadastroConta == null) {
			if (other.dataCadastroConta != null)
				return false;
		} else if (!dataCadastroConta.equals(other.dataCadastroConta))
			return false;
		if (descricaoConta == null) {
			if (other.descricaoConta != null)
				return false;
		} else if (!descricaoConta.equals(other.descricaoConta))
			return false;
		if (favoritaConta != other.favoritaConta)
			return false;
		if (Float.floatToIntBits(saldoInicialConta) != Float
				.floatToIntBits(other.saldoInicialConta))
			return false;
		if (usuario == null) {
			if (other.usuario != null)
				return false;
		} else if (!usuario.equals(other.usuario))
			return false;
		return true;
	}

}
