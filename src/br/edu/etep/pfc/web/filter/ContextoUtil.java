/*
 * Adaptado para o PFC a partir de FinanceiroWeb, exemplo de "Programação Java para a Web".
 * Décio Heinzelmann Luckow e Alexandre Altair de Melo. Editora Novatec, 2010.
 * ISBN 978-85-7522-238-6. Todos os direitos reservados. Atribuição 2.5 Brasil.
 * http://creativecommons.org/licenses/by/2.5/br/ - ver também CREDITOS.md.
 */
package br.edu.etep.pfc.web.filter;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import br.edu.etep.pfc.web.ContextoBean;

public class ContextoUtil {
	public static boolean aviso(String texto) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(texto));
		return false;
	}


	public static ContextoBean getContextoBean() {
		FacesContext context = FacesContext.getCurrentInstance();
		return context.getApplication().evaluateExpressionGet(context, "#{contextoBean}", ContextoBean.class);
	}

	// O JSF resolve uma linha pela posição, que pode ter mudado em outra aba.
	public static boolean mesmaLinha(Integer codigo) {
		FacesContext context = FacesContext.getCurrentInstance();
		String enviado = context.getExternalContext().getRequestParameterMap().get("codigoLinha");
		if (codigo != null && codigo.toString().equals(enviado)) return true;
		context.addMessage(null, new FacesMessage("A lista mudou. Confira os dados e tente novamente."));
		return false;
	}
}
