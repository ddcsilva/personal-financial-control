package br.edu.etep.pfc.web;

import javax.faces.bean.ApplicationScoped;
import javax.faces.bean.ManagedBean;
import br.edu.etep.pfc.util.DataFinanceira;

@ManagedBean(name = "dataPFC")
@ApplicationScoped
public class DataBean {
	public boolean isDemonstracao() {
		return DataFinanceira.DEMONSTRACAO;
	}
}
