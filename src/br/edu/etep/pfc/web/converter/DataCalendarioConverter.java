package br.edu.etep.pfc.web.converter;

import java.util.TimeZone;

import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.convert.ConverterException;
import javax.faces.convert.DateTimeConverter;
import javax.faces.convert.FacesConverter;

@FacesConverter("dataCalendario")
public class DataCalendarioConverter extends DateTimeConverter {
	public DataCalendarioConverter() {
		setPattern("dd/MM/yyyy");
		setTimeZone(TimeZone.getDefault());
	}

	@Override
	public Object getAsObject(FacesContext context, UIComponent campo, String valor) {
		if (valor == null || valor.isEmpty()) return null;
		try {
			if (!valor.matches("[0-9]{2}/[0-9]{2}/[0-9]{4}")) {
				throw new ConverterException("Use o formato dd/MM/aaaa.");
			}
			return super.getAsObject(context, campo, valor);
		} catch (ConverterException e) {
			// O PrimeFaces 3 reutiliza o texto como defaultDate ao reabrir o calendário.
			((UIInput) campo).setSubmittedValue("");
			throw e;
		}
	}
}
