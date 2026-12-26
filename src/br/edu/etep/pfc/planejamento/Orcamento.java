package br.edu.etep.pfc.planejamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import javax.persistence.*;

import br.edu.etep.pfc.categoria.Categoria;
import br.edu.etep.pfc.conta.Conta;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"conta", "categoria", "mes"}))
public class Orcamento {
	@Id @GeneratedValue
	private Integer codigo;
	@ManyToOne @JoinColumn(name = "conta", nullable = false)
	private Conta conta;
	@ManyToOne @JoinColumn(name = "categoria", nullable = false)
	private Categoria categoria;
	@Temporal(TemporalType.DATE) @Column(nullable = false)
	private Date mes;
	@Column(precision = 10, scale = 2, nullable = false)
	private BigDecimal planejado;
	@Transient
	private BigDecimal realizado = BigDecimal.ZERO;

	public Orcamento() {}

	public Orcamento(Conta conta, Categoria categoria, Date mes) {
		this.conta = conta;
		this.categoria = categoria;
		this.mes = mes;
	}

	public Integer getCodigo() { return codigo; }
	public Categoria getCategoria() { return categoria; }
	public void setPlanejado(BigDecimal valor) { planejado = valor; }
	public BigDecimal getPlanejado() { return planejado; }
	public BigDecimal getRealizado() { return realizado; }
	public void setRealizado(BigDecimal valor) { realizado = valor; }
	public BigDecimal getDisponivel() { return planejado.subtract(realizado); }
	public BigDecimal getPercentual() {
		return realizado.movePointRight(2).divide(planejado, 2, RoundingMode.HALF_UP);
	}
	public String getEstado() {
		int comparacao = realizado.compareTo(planejado);
		return comparacao > 0 ? "Excedido" : comparacao == 0 ? "No limite" : "Dentro do limite";
	}
}
