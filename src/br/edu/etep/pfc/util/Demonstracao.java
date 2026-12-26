package br.edu.etep.pfc.util;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.lancamento.Lancamento;
import br.edu.etep.pfc.lancamento.MovimentacaoRN;
import br.edu.etep.pfc.planejamento.Orcamento;
import br.edu.etep.pfc.usuario.Usuario;
import br.edu.etep.pfc.usuario.UsuarioRN;

/** Dois anos fictícios de uma família do Vale do Paraíba. Valores em centavos. */
public final class Demonstracao {
	private final Session session;
	private final Map<String, Categoria> categorias = new HashMap<>();
	private final Random sorteio = new Random(2014);
	private final Usuario usuario = new Usuario();
	private Conta corrente, poupanca, carteira;

	private Demonstracao(Session session) {
		this.session = session;
	}

	public static void iniciar(SessionFactory factory) {
		Session session = factory.getCurrentSession();
		Transaction tx = session.beginTransaction();
		try {
			// O volume pertence à demonstração. Nunca completar nem sobrescrever uma base em uso.
			if (session.createQuery("select codigoUsuario from Usuario").setMaxResults(1).list().isEmpty())
				new Demonstracao(session).popular();
			tx.commit();
		} catch (RuntimeException e) {
			if (tx.isActive()) tx.rollback();
			throw e;
		}
	}

	private void popular() {
		usuario.setNomeUsuario("Marina Prado");
		usuario.setLoginUsuario("marina");
		usuario.setSenhaUsuario("pfc2015");
		usuario.setEmailUsuario("marina@example.test");
		usuario.setAtivoUsuario(true);
		usuario.setNascimentoUsuario(Date.valueOf("1988-06-23"));
		usuario.getPermissao().add("ROLE_ADMINISTRADOR");
		if (!new UsuarioRN().salvar(usuario)) throw new IllegalStateException("Erro no cadastro da demonstração.");
		for (Object item : session.createQuery("from Categoria where usuario=:u").setEntity("u", usuario).list()) {
			Categoria c = (Categoria) item;
			categorias.put(c.getDescricao(), c);
		}

		corrente = conta("Conta corrente", 1250, true);
		poupanca = conta("Poupança", 3200, false);
		carteira = conta("Carteira", 65, false);
		for (int i = 0; i < 24; i++) {
			YearMonth mes = YearMonth.of(2014, 1).plusMonths(i);
			movimentos(mes);
			limite(mes, "Moradia", 1350);
			limite(mes, "Alimentação", 480);
			limite(mes, "Deslocamento", 230);
			limite(mes, "Lazer", 140);
			limite(mes, "Educação", 390);
			limite(mes, "Saúde", 95);
		}
		Lancamento compra = registro(corrente, LocalDate.of(2015, 3, 10), "Educação", "Notebook", 179990);
		for (Lancamento parcela : MovimentacaoRN.serie(compra, "parcelado", 10)) session.save(parcela);
	}

	private Conta conta(String nome, int saldo, boolean favorita) {
		Conta c = new Conta();
		c.setUsuario(usuario);
		c.setDescricaoConta(nome);
		c.setSaldoInicialConta(saldo);
		c.setDataCadastroConta(Date.valueOf("2014-01-01"));
		c.setFavoritaConta(favorita);
		session.save(c);
		return c;
	}

	private void limite(YearMonth mes, String categoria, int reais) {
		Orcamento o = new Orcamento(corrente, categorias.get(categoria), Date.valueOf(mes.atDay(1)));
		o.setPlanejado(BigDecimal.valueOf(reais));
		session.save(o);
	}

	private Lancamento registro(Conta conta, LocalDate data, String grupo, String descricao, int centavos) {
		Lancamento l = new Lancamento();
		l.setUsuario(usuario);
		l.setConta(conta);
		l.setData(Date.valueOf(data));
		l.setCategoria(categorias.get(grupo));
		l.setDescricao(descricao);
		l.setValor(BigDecimal.valueOf(centavos, 2));
		return l;
	}

	private void despesa(YearMonth mes, int dia, String grupo, String descricao, int centavos) {
		session.save(registro(corrente, mes.atDay(dia), grupo, descricao, centavos));
	}

	private void compromisso(YearMonth mes, int dia, String grupo, String descricao, int centavos) {
		Lancamento l = registro(corrente, mes.atDay(dia), grupo, descricao, centavos);
		l.setVencimento(l.getData());
		l.setPendente(mes.equals(DataFinanceira.mes()));
		session.save(l);
	}

	private void movimentos(YearMonth mes) {
		boolean reajuste = mes.getYear() == 2015;
		int salario = reajuste ? 325000 : 296000;
		int numero = mes.getMonthValue();
		session.save(registro(corrente, mes.atDay(5), "Salário", "Pagamento mensal", salario));
		if (numero == 11 || numero == 12)
			session.save(registro(corrente, mes.atDay(numero == 11 ? 28 : 18), "Salário",
					numero == 11 ? "13º salário - adiantamento" : "13º salário - saldo", salario / 2));
		if (numero == 7) {
			session.save(registro(corrente, mes.atDay(2), "Salário", "Adicional de férias", 95000));
			despesa(mes, 14, "Lazer", "Pousada em Ubatuba", 71400);
		}
		if (numero == 3 || numero == 9)
			session.save(registro(corrente, mes.atDay(20), "Rendimento", "Diagramação de catálogo", 38000));
		if (numero == 12) {
			compromisso(mes, 22, "Rendimento", "Fotos da formatura", 45000);
			despesa(mes, 14, "Vestuário", "Presentes de Natal", 18590);
		}
		if (numero == 1) despesa(mes, 16, "Deslocamento", "IPVA", 78965);

		MovimentacaoRN transferencias = new MovimentacaoRN();
		transferencias.transferir(usuario, corrente, poupanca, Date.valueOf(mes.atDay(6)),
				BigDecimal.valueOf(numero == 11 ? 1200 : 310), "Reserva");
		transferencias.transferir(usuario, corrente, carteira, Date.valueOf(mes.atDay(7)),
				BigDecimal.valueOf(140), "Saque");
		session.save(registro(poupanca, mes.atDay(6), "Rendimento", "Juros da poupança",
				1815 + 170 * (numero - 1 + (reajuste ? 12 : 0)) + sorteio.nextInt(230)));
		despesa(mes, 2, "Despesas Financeiras", "Tarifa bancária", 1290);
		despesa(mes, 3, "Alimentação", "Compra do mês", 24300 + sorteio.nextInt(8700));
		despesa(mes, 4, "Deslocamento", "Posto da avenida", 9100 + sorteio.nextInt(2700));
		despesa(mes, 5, "Educação", "Curso de inglês", reajuste ? 22800 : 20900);
		despesa(mes, 8, "Moradia", "Aluguel", reajuste ? 92500 : 85000);
		despesa(mes, 9, "Moradia", "Condomínio", 18425 + sorteio.nextInt(1600));
		despesa(mes, 10, "Saúde", "Farmácia", 1850 + sorteio.nextInt(5600));
		despesa(mes, 11, "Lazer", numero % 2 == 0 ? "Cinema no CenterVale" : "Teatro", 3600);
		compromisso(mes, 12, "Moradia", "Internet", reajuste ? 8900 : 7990);
		despesa(mes, 13, "Alimentação", "Almoço em família", 6650 + sorteio.nextInt(3600));
		despesa(mes, 15, "Deslocamento", "Combustível", 8600 + sorteio.nextInt(3500));
		compromisso(mes, 16, "Moradia", "Energia elétrica", 7800 + sorteio.nextInt(3800));
		despesa(mes, 17, "Alimentação", "Supermercado", 11850 + sorteio.nextInt(4700));
		despesa(mes, 19, "Cuidados Pessoais", "Cabeleireiro", 4200);
		compromisso(mes, 21, "Moradia", "Água", 3440 + sorteio.nextInt(1670));
		despesa(mes, 23, "Deslocamento", "Pedágio na Dutra", 2160);
		despesa(mes, 26, "Lazer", "Pizzaria", 5290 + sorteio.nextInt(1800));
		despesa(mes, 28, "Moradia", "Celular", 4990);

		session.save(registro(carteira, mes.atDay(8), "Alimentação", "Feira do bairro", 3400 + sorteio.nextInt(1250)));
		session.save(registro(carteira, mes.atDay(12), "Deslocamento", "Estacionamento", 1200));
		session.save(registro(carteira, mes.atDay(16), "Alimentação", "Padaria", 1520 + sorteio.nextInt(400)));
		session.save(registro(carteira, mes.atDay(20), "Lazer", "Aluguel da quadra", 2500));
		session.save(registro(carteira, mes.atDay(25), "Alimentação", "Pastel e caldo de cana", 1430));
		session.save(registro(carteira, mes.atDay(27), "Educação", "Sebo", 2600 + sorteio.nextInt(850)));
	}
}
