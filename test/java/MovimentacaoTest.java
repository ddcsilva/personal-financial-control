package br.edu.etep.pfc.lancamento;

import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;
import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.conta.Conta;
import br.edu.etep.pfc.planejamento.Orcamento;
import br.edu.etep.pfc.usuario.Usuario;

public class MovimentacaoTest {

    private Lancamento compra(String valor) {
        Lancamento l = new Lancamento();
        l.setConta(new Conta());
        Categoria categoria = new Categoria(null, null, "Lazer", -1);
        categoria.setCodigo(1);
        l.setCategoria(categoria);
        l.setData(Date.valueOf("2015-01-31"));
        l.setDescricao("Teatro");
        l.setValor(new BigDecimal(valor));
        return l;
    }

    @Test public void distribuiCentavos() {
        for (int n : new int[]{2, 3, 12, 119, 120}) {
            for (long total : new long[]{n, n+1, 12345, 9999999999L}) {
                BigDecimal valor = BigDecimal.valueOf(total, 2);
                List<Lancamento> parcelas = MovimentacaoRN.serie(compra(valor.toPlainString()), "parcelado", n);
                assertEquals(n, parcelas.size());
                assertEquals(valor, parcelas.stream().map(Lancamento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add));
                assertTrue(parcelas.get(n-1).getValor().signum() > 0);
                assertTrue(parcelas.get(0).getValor().subtract(parcelas.get(n-1).getValor()).abs()
                        .compareTo(new BigDecimal("0.01")) <= 0);
            }
        }
    }

    @Test public void mantemDiaOriginal() {
        Lancamento aluguel = compra("101.10");
        aluguel.setPendente(true);
        List<Lancamento> lista = MovimentacaoRN.serie(aluguel, "mensal", 13);
        assertEquals(Date.valueOf("2015-02-28"), lista.get(1).getVencimento());
        assertEquals(Date.valueOf("2015-03-31"), lista.get(2).getVencimento());
        assertEquals(Date.valueOf("2016-01-31"), lista.get(12).getVencimento());
        for (Lancamento l : lista) {
            assertTrue(l.isPendente());
            assertEquals(aluguel.getValor(), l.getValor());
            assertEquals(l.getVencimento(), l.getData());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void recusaParcelaZerada() {
        MovimentacaoRN.serie(compra("0.01"), "parcelado", 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void recusaModalidadeInvalida() {
        MovimentacaoRN.serie(compra("1.00"), "anual", 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void recusaMesForaDoCalendario() {
        Lancamento compra = compra("100.00");
        compra.setData(Date.valueOf("9999-12-01"));
        MovimentacaoRN.serie(compra, "mensal", 2);
    }

    @Test public void ignoraTransferenciaNoResultado() {
        Lancamento saida = compra("50.00");
        saida.setTransferencia("par");
        ResumoFinanceiro resumo = new ResumoFinanceiro(YearMonth.of(2015,1), 6, new BigDecimal("42.00"),
                Arrays.asList(saida, compra("8.00")));
        assertEquals(new BigDecimal("-8.00"), resumo.getAtual().getResultado());
        assertEquals(new BigDecimal("42.00"), resumo.getSaldo());
    }

    @Test(expected = IllegalArgumentException.class)
    public void recusaMesmaConta() {
        Conta conta = new Conta();
        conta.setCodigoConta(10);
        new MovimentacaoRN().transferir(new Usuario(), conta, conta, new java.util.Date(), BigDecimal.ONE, "");
    }

    @Test public void limitePorCentavo() {
        Orcamento o = new Orcamento();
        o.setPlanejado(new BigDecimal("100.00"));
        o.setRealizado(new BigDecimal("99.99"));
        assertEquals("Dentro do limite",o.getEstado());
        o.setRealizado(o.getPlanejado());
        assertEquals("No limite", o.getEstado());
        o.setRealizado(new BigDecimal("100.01"));
        assertEquals("Excedido", o.getEstado());
        assertEquals(new BigDecimal("100.01"), o.getPercentual());
        assertEquals(new BigDecimal("-0.01"), o.getDisponivel());
    }
}
