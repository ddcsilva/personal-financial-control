package br.edu.etep.pfc.web;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Locale;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import br.edu.etep.pfc.lancamento.Lancamento;
import br.edu.etep.pfc.web.filter.ContextoUtil;

@ManagedBean
@ViewScoped
public class FiltroBean implements Serializable {
	private static final long serialVersionUID = 1L;
	private Date inicio, fim;
	private String texto;
	private Integer categoria;
	private BigDecimal minimo, maximo;
	private boolean ativo;

	public void aplicar() {
		ativo = false;
		if (inicio != null && fim != null && inicio.after(fim)) {
			ContextoUtil.aviso("O início do filtro deve ser anterior ou igual ao fim.");
		} else if ((minimo != null && minimo.signum() < 0) || (maximo != null && maximo.signum() < 0)
				|| (minimo != null && maximo != null && minimo.compareTo(maximo) > 0)) {
			ContextoUtil.aviso("Confira o intervalo de valores. Use valores positivos em ordem crescente.");
		} else {
			ativo = true;
		}
	}

	public boolean aceita(Lancamento l) {
		if (!ativo) return true;
		if (categoria != null && categoria > 0 && (l.getTransferencia() != null
				|| !categoria.equals(l.getCategoria().getCodigo()))) return false;
		if (texto != null && !texto.trim().isEmpty() && (l.getDescricao() == null
				|| !l.getDescricao().toLowerCase(Locale.ROOT).contains(texto.trim().toLowerCase(Locale.ROOT)))) return false;
		return (minimo == null || l.getValor().compareTo(minimo) >= 0)
				&& (maximo == null || l.getValor().compareTo(maximo) <= 0);
	}

	public boolean isAtivo() { return ativo; }
	public Date getInicio() { return inicio; }
	public void setInicio(Date valor) { inicio = valor; }
	public Date getFim() { return fim; }
	public void setFim(Date valor) { fim = valor; }
	public String getTexto() { return texto; }
	public void setTexto(String valor) { texto = valor; }
	public Integer getCategoria() { return categoria; }
	public void setCategoria(Integer valor) { categoria = valor; }
	public BigDecimal getMinimo() { return minimo; }
	public void setMinimo(BigDecimal valor) { minimo = valor; }
	public BigDecimal getMaximo() { return maximo; }
	public void setMaximo(BigDecimal valor) { maximo = valor; }
}
