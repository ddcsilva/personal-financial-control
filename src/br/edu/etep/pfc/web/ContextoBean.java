/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.web;

import java.util.List;
import java.util.Map;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;

import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.conta.ContaRN;
import br.edu.etep.pfc.usuario.Usuario;

@ManagedBean(name = "contextoBean")
@RequestScoped
public class ContextoBean {
	public Usuario getUsuarioLogado() {
		return (Usuario) FacesContext.getCurrentInstance().getExternalContext().getRequestMap().get("usuarioPFC");
	}

	// A sessão guarda apenas o código. A entidade vem da transação atual.
	private Map<String, Object> sessao() {
		return FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
	}

	public Conta getContaAtiva() {
		Usuario usuario = getUsuarioLogado();
		if (usuario == null) return null;

		ContaRN rn = new ContaRN();
		Integer codigo = (Integer) sessao().get("contaAtiva");
		Conta conta = codigo == null ? null : rn.carregar(codigo);
		if (conta == null || !conta.getUsuario().getCodigoUsuario().equals(usuario.getCodigoUsuario())) {
			conta = rn.buscarFavorita(usuario);
			if (conta == null) {
				List<Conta> contas = rn.listar(usuario);
				if (contas.isEmpty()) return null;
				conta = contas.get(0);
			}
			sessao().put("contaAtiva", conta.getCodigoConta());
		}
		return conta;
	}

	public Integer getCodigoContaAtiva() {
		Conta conta = getContaAtiva();
		return conta == null ? null : conta.getCodigoConta();
	}

	public void setCodigoContaAtiva(Integer codigo) {
		Conta conta = codigo == null ? null : new ContaRN().carregar(codigo);
		if (conta != null && conta.getUsuario().getCodigoUsuario().equals(getUsuarioLogado().getCodigoUsuario())) {
			sessao().put("contaAtiva", codigo);
		}
	}
}
