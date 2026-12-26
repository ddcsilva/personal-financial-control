package br.edu.etep.pfc.usuario;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;

import br.edu.etep.pfc.util.HibernateUtil;
import br.edu.etep.pfc.util.UtilException;
import br.edu.etep.pfc.web.util.EmailUtil;

public class RecuperacaoRN {

	private static final SecureRandom ALEATORIO = new SecureRandom();
	private static final Base64.Encoder BASE64 = Base64.getUrlEncoder().withoutPadding();

	private String resumo(String chave) {
		try {
			byte[] bytes = MessageDigest.getInstance("SHA-256").digest(chave.getBytes(StandardCharsets.US_ASCII));
			StringBuilder hex = new StringBuilder();
			for (byte b : bytes) hex.append(String.format("%02x", b & 255));
			return hex.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	public void solicitar(String login, String email) throws UtilException {
		Usuario u = new UsuarioRN().buscaPorLogin(login.trim());
		if (u == null || !u.isAtivoUsuario() || !email.trim().equalsIgnoreCase(u.getEmailUsuario())) return;
		byte[] bytes = new byte[32];
		ALEATORIO.nextBytes(bytes);
		String chave = BASE64.encodeToString(bytes);
		String base = System.getenv("PFC_URL");
		if (base == null) base = "http://localhost:2014/PFC";
		String texto = "Para definir uma nova senha, use este link em até 30 minutos:\n\n"
				+ base + "/publico/redefinir.jsf?chave=" + chave
				+ "\n\nSe você não fez este pedido, ignore a mensagem.";
		new EmailUtil().enviarEmail(null, u.getEmailUsuario(), "Redefinir senha do PFC", texto);
		u.recuperacao(resumo(chave), new Date(System.currentTimeMillis() + 30 * 60 * 1000L));
	}

	public boolean redefinir(String chave, String senha) {
		if (chave == null || !chave.matches("[a-zA-Z0-9_-]{43}")) return false;
		// Consumir a chave e substituir a senha na mesma operação impede o reuso entre abas.
		return HibernateUtil.getSessionFactory().getCurrentSession().createQuery(
				"update Usuario set senhaUsuario = :senha, versaoSenha = versaoSenha + 1, "
				+ "chaveRecuperacao = null, validadeChave = null where chaveRecuperacao = :chave "
				+ "and validadeChave > :agora and ativoUsuario = true")
				.setString("senha", Senhas.proteger(senha)).setString("chave", resumo(chave))
				.setTimestamp("agora", new Date()).executeUpdate() == 1;
	}
}
