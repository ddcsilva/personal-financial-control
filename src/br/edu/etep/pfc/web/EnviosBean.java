package br.edu.etep.pfc.web;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

@ManagedBean
@SessionScoped
public class EnviosBean implements Serializable {
	private static final long serialVersionUID = 1L;
	private final Set<String> formularios = new LinkedHashSet<>();

	// Cada formulário renderizado pode gravar só uma vez, mesmo com duas requisições simultâneas.
	public synchronized String emitir() {
		if (formularios.size() >= 100) formularios.remove(formularios.iterator().next());
		String chave = UUID.randomUUID().toString();
		formularios.add(chave);
		return chave;
	}

	public synchronized boolean consumir(String chave) {
		return formularios.remove(chave);
	}
}
