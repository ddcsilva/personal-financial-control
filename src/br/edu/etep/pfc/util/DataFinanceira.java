package br.edu.etep.pfc.util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;

/** Data dos movimentos. Prazos de acesso, e-mails e sessões usam sempre o relógio real. */
public final class DataFinanceira {
	public static final boolean DEMONSTRACAO = "2015".equals(System.getenv("PFC_DEMO"));
	private static final LocalDate REFERENCIA = LocalDate.of(2015, 12, 15);

	private DataFinanceira() {}

	public static LocalDate hoje() {
		return DEMONSTRACAO ? REFERENCIA : LocalDate.now();
	}

	public static Date data() {
		return Date.valueOf(hoje());
	}

	public static YearMonth mes() {
		return YearMonth.from(hoje());
	}
}
