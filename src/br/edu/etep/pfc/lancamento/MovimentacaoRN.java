package br.edu.etep.pfc.lancamento;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.categoria.CategoriaRN;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.usuario.Usuario;

public class MovimentacaoRN {
	private static Lancamento movimento(Conta conta, Categoria categoria, java.util.Date data,
			String descricao, BigDecimal valor) {
		Lancamento l = new Lancamento();
		l.setConta(conta);
		l.setUsuario(conta.getUsuario());
		l.setCategoria(categoria);
		l.setData(data);
		l.setDescricao(descricao);
		l.setValor(valor);
		return l;
	}

	public static List<Lancamento> serie(Lancamento base, String tipo, int quantidade) {
		boolean dividir = "parcelado".equals(tipo);
		if (!dividir && !"mensal".equals(tipo)) throw new IllegalArgumentException("Escolha a modalidade.");
		if (quantidade < 2 || quantidade > 120) throw new IllegalArgumentException("Informe de 2 a 120 meses.");
		long centavos = base.getValor().movePointRight(2).longValueExact();
		if (dividir && centavos < quantidade) throw new IllegalArgumentException("Cada parcela deve ter pelo menos um centavo.");
		LocalDate primeira = new Date(base.getData().getTime()).toLocalDate();
		if (primeira.plusMonths(quantidade - 1).getYear() > 9999)
			throw new IllegalArgumentException("A série ultrapassa o ano 9999.");
		List<Lancamento> lista = new ArrayList<>();
		for (int i = 0; i < quantidade; i++) {
			// Partir sempre do dia original para voltar ao dia 31 depois de fevereiro.
			Date data = Date.valueOf(primeira.plusMonths(i));
			long valor = dividir ? centavos / quantidade + (i < centavos % quantidade ? 1 : 0) : centavos;
			Lancamento l = movimento(base.getConta(), base.getCategoria(), data,
					base.getDescricao() + " (" + (i + 1) + "/" + quantidade + ")", BigDecimal.valueOf(valor, 2));
			if (base.isPendente()) {
				l.setPendente(true);
				l.setVencimento(data);
			}
			lista.add(l);
		}
		return lista;
	}

	public void transferir(Usuario usuario, Conta origem, Conta destino, java.util.Date data, BigDecimal valor, String nota) {
		if (origem == null || destino == null || origem.getCodigoConta().equals(destino.getCodigoConta())
				|| !origem.getUsuario().getCodigoUsuario().equals(usuario.getCodigoUsuario())
				|| !destino.getUsuario().getCodigoUsuario().equals(usuario.getCodigoUsuario()))
			throw new IllegalArgumentException("Escolha outra conta de destino.");
		if (valor.signum() <= 0) throw new IllegalArgumentException("Informe um valor maior que zero.");
		Categoria entrada = null, saida = null;
		for (Categoria c : new CategoriaRN().listar(usuario)) {
			if (c.getFator() > 0) entrada = c;
			if (c.getFator() < 0) saida = c;
		}
		if (entrada == null || saida == null) throw new IllegalArgumentException("Faltam categorias de receita ou despesa.");
		String id = UUID.randomUUID().toString();
		String detalhe = nota == null || nota.trim().isEmpty() ? "" : " - " + nota.trim();
		Lancamento debito = movimento(origem, saida, data, "Para " + destino.getDescricaoConta() + detalhe, valor);
		Lancamento credito = movimento(destino, entrada, data, "De " + origem.getDescricaoConta() + detalhe, valor);
		debito.setTransferencia(id);
		credito.setTransferencia(id);
		// Compartilham a transação aberta pelo filtro do Hibernate.
		LancamentoRN rn = new LancamentoRN();
		rn.salvar(debito);
		rn.salvar(credito);
	}
}
