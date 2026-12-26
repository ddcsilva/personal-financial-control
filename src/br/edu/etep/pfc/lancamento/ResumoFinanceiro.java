package br.edu.etep.pfc.lancamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import br.edu.etep.pfc.categoria.Categoria;

public class ResumoFinanceiro {

	private static final DateTimeFormatter ROTULO = DateTimeFormatter.ofPattern("MMM/uu", new Locale("pt", "BR"));

	private final Map<YearMonth, Mes> historico = new LinkedHashMap<>();
	private final Mes atual;
	private final BigDecimal saldo;

	// A lista já vem limitada à conta e à data de corte do saldo.
	public ResumoFinanceiro(YearMonth referencia, int meses, BigDecimal saldo, List<Lancamento> lancamentos) {
		this.saldo = saldo;
		for (int i = meses - 1; i >= 0; i--) {
			YearMonth periodo = referencia.minusMonths(i);
			historico.put(periodo, new Mes(periodo));
		}
		atual = historico.get(referencia);
		for (Lancamento l : lancamentos) {
			if (l.getTransferencia() != null) continue;
			if (l.getData() == null || l.getValor() == null) continue;
			Mes mes = historico.get(YearMonth.from(new Date(l.getData().getTime()).toLocalDate()));
			if (mes == null) continue;
			Categoria categoria = l.getCategoria();
			Grupo grupo = categoria.getFator() > 0 ? mes.receitas : mes.despesas;
			grupo.somar(categoria, l.getValor(), mes == atual);
		}

		// As duas séries do histórico precisam da mesma escala para serem comparáveis.
		BigDecimal maior = BigDecimal.ZERO;
		for (Mes mes : historico.values()) {
			maior = maior.max(mes.receitas.total).max(mes.despesas.total);
		}
		for (Mes mes : historico.values()) {
			mes.receitas.largura = percentual(mes.receitas.total, maior);
			mes.despesas.largura = percentual(mes.despesas.total, maior);
		}
	}

	private static BigDecimal percentual(BigDecimal valor, BigDecimal total) {
		if (total.signum() == 0) return BigDecimal.ZERO;
		return valor.movePointRight(2).divide(total, 2, RoundingMode.HALF_UP);
	}

	public List<Mes> getHistorico() { return new ArrayList<>(historico.values()); }
	public Mes getAtual() { return atual; }
	public BigDecimal getSaldo() { return saldo; }

	public static class Mes {
		private final String rotulo;
		private final Grupo receitas = new Grupo();
		private final Grupo despesas = new Grupo();

		private Mes(YearMonth periodo) { rotulo = periodo.format(ROTULO); }

		public String getRotulo() { return rotulo; }
		public Grupo getReceitas() { return receitas; }
		public Grupo getDespesas() { return despesas; }
		public BigDecimal getResultado() { return receitas.total.subtract(despesas.total); }
	}

	public static class Grupo {
		private BigDecimal total = BigDecimal.ZERO;
		private BigDecimal largura;
		private final Map<Integer, Parcela> categorias = new LinkedHashMap<>();

		private void somar(Categoria categoria, BigDecimal valor, boolean detalhar) {
			total = total.add(valor);
			if (detalhar) {
				Parcela parcela = categorias.get(categoria.getCodigo());
				if (parcela == null) {
					parcela = new Parcela(categoria);
					categorias.put(categoria.getCodigo(), parcela);
				}
				parcela.valor = parcela.valor.add(valor);
			}
		}

		public BigDecimal getTotal() { return total; }
		public BigDecimal getLargura() { return largura; }

		public List<Parcela> getCategorias() {
			List<Parcela> lista = new ArrayList<>(categorias.values());
			lista.sort(new Comparator<Parcela>() {
				public int compare(Parcela a, Parcela b) {
					int ordem = b.getValor().compareTo(a.getValor());
					return ordem != 0 ? ordem : a.getDescricao().compareTo(b.getDescricao());
				}
			});
			return lista;
		}

		public class Parcela {
			private final String descricao;
			private BigDecimal valor = BigDecimal.ZERO;

			private Parcela(Categoria categoria) {
				String caminho = categoria.getDescricao();
				Categoria pai = categoria.getPai();
				while (pai != null && pai.getPai() != null) {
					caminho = pai.getDescricao() + " / " + caminho;
					pai = pai.getPai();
				}
				descricao = caminho;
			}

			public String getDescricao() { return descricao; }
			public BigDecimal getValor() { return valor; }
			public BigDecimal getPercentual() { return percentual(valor, total); }
		}
	}
}
