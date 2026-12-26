package br.edu.etep.pfc.usuario;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.security.authentication.encoding.PasswordEncoder;

public class Senhas implements PasswordEncoder {

	public static boolean aceita(String senha) {
		return senha != null && !senha.trim().isEmpty() && senha.getBytes(StandardCharsets.UTF_8).length <= 72;
	}

	public static String proteger(String senha) {
		if (!aceita(senha)) throw new IllegalArgumentException("Senha fora dos limites.");
		return BCrypt.hashpw(senha, BCrypt.gensalt(10));
	}

	public String encodePassword(String senha, Object salt) {
		return proteger(senha);
	}

	public boolean isPasswordValid(String hash, String senha, Object salt) {
		return hash != null && aceita(senha) && BCrypt.checkpw(senha, hash);
	}

	// O marcador é independente do conteúdo da senha. Um reinício não recalcula os hashes.
	@SuppressWarnings("unchecked")
	public static void migrar(SessionFactory fabrica) {
		Session session = fabrica.openSession();
		Transaction tx = session.beginTransaction();
		try {
			List<Usuario> antigos = session.createQuery("from Usuario where versaoSenha is null").list();
			for (Usuario u : antigos) u.trocarSenha(u.getSenhaUsuario());
			tx.commit();
		} catch (RuntimeException e) {
			if (tx.isActive()) tx.rollback();
			throw e;
		} finally {
			session.close();
		}
	}
}
