/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.conta;

import br.edu.etep.pfc.util.DataFinanceira;

import java.util.List;

import br.edu.etep.pfc.usuario.Usuario;
import br.edu.etep.pfc.util.DAOFactory;

public class ContaRN {

	private ContaDAO contaDAO;

	public ContaRN() {
		this.contaDAO = DAOFactory.criarContaDAO();
	}

	public List<Conta> listar(Usuario usuario) {
		return this.contaDAO.listar(usuario);
	}

	public Conta carregar(Integer conta) {
		return this.contaDAO.carregar(conta);
	}

	public void salvar(Conta conta) {
		if (conta.getCodigoConta() == null || conta.getCodigoConta() <= 0) {
			conta.setDataCadastroConta(DataFinanceira.data());
		}
		this.contaDAO.salvar(conta);
	}

	public void excluir(Conta conta) {
		this.contaDAO.excluir(conta);
	}

	public void excluir(Usuario usuario) {
		List<Conta> lista = this.listar(usuario);
		for (Conta conta:lista) {
			this.contaDAO.excluir(conta);
		}
	}

	public void tornarFavorita(Conta contaFavorita) {
		Conta conta = this.buscarFavorita(contaFavorita.getUsuario());
		if (conta != null) {
			conta.setFavoritaConta(false);
			this.contaDAO.salvar(conta);
		}

		contaFavorita.setFavoritaConta(true);
		this.contaDAO.salvar(contaFavorita);
	}

	public Conta buscarFavorita(Usuario usuario) {
		return this.contaDAO.buscarFavorita(usuario);
	}
}
