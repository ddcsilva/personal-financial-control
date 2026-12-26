package br.edu.etep.pfc.web.converter;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

@FacesConverter("valor")
public class ValorConverter implements Converter {
	public Object getAsObject(FacesContext context, UIComponent campo, String texto) {
		if (texto == null || texto.trim().isEmpty()) return null;
		String valor = texto.trim();
		if (!valor.matches("-?(?:[0-9]+|[0-9]{1,3}(?:\\.[0-9]{3})+)(?:,[0-9]{1,2})?")) {
			throw new ConverterException(new FacesMessage("Informe um valor como 1.234,56."));
		}
		BigDecimal numero = new BigDecimal(valor.replace(".", "").replace(',', '.'));
		if (numero.abs().compareTo(new BigDecimal("99999999.99")) > 0) {
			throw new ConverterException(new FacesMessage("O valor máximo é 99.999.999,99."));
		}
		// O saldo inicial usa FLOAT no banco original. Não descarte centavos em silêncio.
		if (campo.getId().equals("saldoInicial")) {
			float saldo = numero.floatValue();
			if (new BigDecimal(Float.toString(saldo)).compareTo(numero) != 0) {
				throw new ConverterException(new FacesMessage("O saldo excede a precisão da conta."));
			}
			return saldo;
		}
		return numero;
	}

	public String getAsString(FacesContext context, UIComponent campo, Object valor) {
		if (valor == null) return "";
		NumberFormat formato = NumberFormat.getNumberInstance(new Locale("pt", "BR"));
		formato.setMinimumFractionDigits(2);
		formato.setMaximumFractionDigits(2);
		return formato.format(new BigDecimal(valor.toString()));
	}
}
