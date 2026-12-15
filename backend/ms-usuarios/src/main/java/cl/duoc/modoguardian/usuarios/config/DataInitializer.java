package cl.duoc.modoguardian.usuarios.config;

import cl.duoc.modoguardian.usuarios.entity.Rol;
import cl.duoc.modoguardian.usuarios.entity.Usuario;
import cl.duoc.modoguardian.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea el administrador inicial si la tabla de usuarios no tiene ningún ADMIN. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public DataInitializer(UsuarioRepository repo, PasswordEncoder encoder,
                           @Value("${app.admin.email}") String email,
                           @Value("${app.admin.password}") String password) {
        this.repo = repo;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (repo.findByRol(Rol.ADMIN).isEmpty() && !repo.existsByEmailIgnoreCase(email)) {
            repo.save(new Usuario("Administrador", email, encoder.encode(password), null, Rol.ADMIN));
            log.info("Administrador inicial creado: {}", email);
        }
    }
}
