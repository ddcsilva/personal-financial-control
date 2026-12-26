/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.web;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.model.SelectItem;

import org.primefaces.event.NodeSelectEvent;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;

import br.edu.etep.pfc.planejamento.PlanejamentoRN;
import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.categoria.CategoriaRN;
import br.edu.etep.pfc.lancamento.LancamentoRN;
import br.edu.etep.pfc.web.filter.ContextoUtil;

@ManagedBean(name = "categoriaBean")
@RequestScoped
public class CategoriaBean {

	private TreeNode categoriasTree;
	private Categoria editada = new Categoria();
	private List<SelectItem> categoriasSelect;
	private boolean mostraEdicao = false;

	public void novo() {
		Categoria pai = null;
		if (this.editada.getCodigo() != null) {
			CategoriaRN categoriaRN = new CategoriaRN();
			pai = categoriaRN.carregar(this.editada.getCodigo());
		}
		this.editada = new Categoria();
		this.editada.setPai(pai);
		this.mostraEdicao = true;
	}

	public void selecionar(NodeSelectEvent event) {
		this.editada = (Categoria) event.getTreeNode().getData();

		Categoria pai = this.editada.getPai();
		if (this.editada != null && pai != null && pai.getCodigo() != null) {
			this.mostraEdicao = true;
		} else {
			this.mostraEdicao = false;
		}
	}

	private void aviso(String texto) {
		mostraEdicao = true;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(texto));
	}

	private boolean permitida(Categoria categoria) {
		return categoria != null && categoria.getUsuario().getCodigoUsuario().equals(
				ContextoUtil.getContextoBean().getUsuarioLogado().getCodigoUsuario());
	}

	public void salvar() {
		CategoriaRN rn = new CategoriaRN();
		Categoria atual = new Categoria();
		if (editada.getCodigo() != null) {
			atual = rn.carregar(editada.getCodigo());
			if (!permitida(atual) || atual.getPai() == null) {
				aviso("Categoria indisponível.");
				return;
			}
		}
		if (!permitida(editada.getPai())) {
			aviso("Escolha uma categoria pai.");
			return;
		}
		for (Categoria pai = editada.getPai(); pai != null; pai = pai.getPai()) {
			if (pai.getCodigo().equals(atual.getCodigo())) {
				aviso("Uma categoria não pode ser filha de si mesma ou de suas subcategorias.");
				return;
			}
		}
		if (atual.getCodigo() != null && editada.getPai().getFator() != atual.getFator()
				&& new PlanejamentoRN().temOrcamento(atual)) {
			aviso("Remova os limites do orçamento antes de mover a categoria para receitas.");
			return;
		}
		atual.setUsuario(ContextoUtil.getContextoBean().getUsuarioLogado());
		atual.setDescricao(editada.getDescricao().trim());
		atual.setPai(editada.getPai());
		rn.salvar(atual);
		limpar();
	}

	public void excluir() {
		CategoriaRN rn = new CategoriaRN();
		if (editada.getCodigo() == null) return;
		Categoria atual = rn.carregar(editada.getCodigo());
		if (!permitida(atual) || atual.getPai() == null) {
			aviso("Categoria indisponível.");
		} else if (!atual.getFilhos().isEmpty()) {
			aviso("Mova ou exclua primeiro as subcategorias.");
		} else if (new PlanejamentoRN().temOrcamento(atual)) {
			aviso("A categoria possui orçamentos.");
		} else if (new LancamentoRN().temLancamentos(atual)) {
			aviso("A categoria possui lançamentos e não pode ser excluída.");
		} else {
			rn.excluir(atual);
			limpar();
		}
	}

	private void limpar() {
		editada = new Categoria();
		mostraEdicao = false;
		categoriasTree = null;
		categoriasSelect = null;
	}

	public TreeNode getCategoriasTree() {
		if (this.categoriasTree == null) {
			ContextoBean contextoBean = ContextoUtil.getContextoBean();

			CategoriaRN categoriaRN = new CategoriaRN();
			List<Categoria> categorias = categoriaRN.listar(contextoBean
					.getUsuarioLogado());

			this.categoriasTree = new DefaultTreeNode(null, null);
			this.montaDadosTree(this.categoriasTree, categorias);
		}
		return this.categoriasTree;
	}

	private void montaDadosTree(TreeNode pai, List<Categoria> lista) {
		if (lista != null && lista.size() > 0) {
			TreeNode filho = null;
			for (Categoria categoria : lista) {
				filho = new DefaultTreeNode(categoria, pai);
				this.montaDadosTree(filho, categoria.getFilhos());
			}
		}
	}

	public List<SelectItem> getOpcoes() { return opcoes(false); }
	public List<SelectItem> getDespesas() { return opcoes(true); }

	private List<SelectItem> opcoes(boolean despesas) {
		List<SelectItem> itens = new ArrayList<>();
		for (SelectItem item : getCategoriasSelect()) {
			Categoria categoria = (Categoria) item.getValue();
			if (!despesas || categoria.getFator() < 0) {
				itens.add(new SelectItem(categoria.getCodigo(), item.getLabel()));
			}
		}
		return itens;
	}

	public List<SelectItem> getCategoriasSelect() {
		if (this.categoriasSelect == null) {
			this.categoriasSelect = new ArrayList<SelectItem>();
			ContextoBean contextoBean = ContextoUtil.getContextoBean();

			CategoriaRN categoriaRN = new CategoriaRN();
			List<Categoria> categorias = categoriaRN.listar(contextoBean
					.getUsuarioLogado());
			this.montaDadosSelect(this.categoriasSelect, categorias, "");
		}
		return categoriasSelect;
	}

	private void montaDadosSelect(List<SelectItem> select,
			List<Categoria> categorias, String prefixo) {

		SelectItem item = null;
		if (categorias != null) {
			for (Categoria categoria : categorias) {
				item = new SelectItem(categoria, prefixo
						+ categoria.getDescricao());
				item.setEscape(true);
				select.add(item);
				this.montaDadosSelect(select, categoria.getFilhos(), prefixo
						+ "\u00a0\u00a0");
			}
		}
	}

	public boolean isMostraEdicao() {
		return mostraEdicao || FacesContext.getCurrentInstance().isValidationFailed();
	}

	public void setMostraEdicao(boolean mostraEdicao) {
		this.mostraEdicao = mostraEdicao;
	}

	public Categoria getEditada() {
		return editada;
	}

	public void setEditada(Categoria editada) {
		this.editada = editada;
	}
}
