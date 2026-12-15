package cl.duoc.modoguardian.usuarios.service;

import cl.duoc.modoguardian.usuarios.dto.*;
import cl.duoc.modoguardian.usuarios.entity.CodigoRecuperacion;
import cl.duoc.modoguardian.usuarios.entity.Rol;
import cl.duoc.modoguardian.usuarios.entity.Usuario;
import cl.duoc.modoguardian.usuarios.exception.ConflictoException;
import cl.duoc.modoguardian.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.modoguardian.usuarios.exception.NegocioException;
import cl.duoc.modoguardian.usuarios.repository.CodigoRecuperacionRepository;
import cl.duoc.modoguardian.usuarios.repository.UsuarioRepository;
import cl.duoc.modoguardian.usuarios.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepo;
    private final CodigoRecuperacionRepository codigoRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final boolean exponerCodigo;
    private final int minutosCodigo;

    public AuthService(UsuarioRepository usuarioRepo, CodigoRecuperacionRepository codigoRepo,
                       PasswordEncoder encoder, JwtService jwtService,
                       @Value("${app.recovery.expose-code}") boolean exponerCodigo,
                       @Value("${app.recovery.expiration-minutes}") int minutosCodigo) {
        this.usuarioRepo = usuarioRepo;
        this.codigoRepo = codigoRepo;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.exponerCodigo = exponerCodigo;
        this.minutosCodigo = minutosCodigo;
    }

    /** Registro público: siempre crea usuarios con rol CLIENTE. */
    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String email = req.email().trim().toLowerCase();
        if (usuarioRepo.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        Usuario u = usuarioRepo.save(new Usuario(req.nombre().trim(), email,
                encoder.encode(req.password()), vacioANulo(req.telefono()), Rol.CLIENTE));
        return respuesta(u);
    }

    public AuthResponse login(LoginRequest req) {
        Usuario u = usuarioRepo.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos"));
        if (!encoder.matches(req.password(), u.getPasswordHash())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos");
        }
        if (!u.isActivo()) {
            throw new CredencialesInvalidasException("La cuenta está desactivada");
        }
        return respuesta(u);
    }

    @Transactional
    public RecuperarResponse solicitarRecuperacion(RecuperarRequest req) {
        String email = req.email().trim().toLowerCase();
        String mensaje = "Si el correo está registrado, se generó un código de recuperación";
        if (!usuarioRepo.existsByEmailIgnoreCase(email)) {
            return new RecuperarResponse(mensaje, null, minutosCodigo);
        }
        String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
        codigoRepo.save(new CodigoRecuperacion(email, codigo, LocalDateTime.now().plusMinutes(minutosCodigo)));
        log.info("Código de recuperación generado para {}", email);
        return new RecuperarResponse(mensaje, exponerCodigo ? codigo : null, minutosCodigo);
    }

    @Transactional
    public MensajeResponse restablecer(RestablecerRequest req) {
        String email = req.email().trim().toLowerCase();
        CodigoRecuperacion c = codigoRepo.findTopByEmailIgnoreCaseAndCodigoOrderByIdDesc(email, req.codigo())
                .orElseThrow(() -> new NegocioException("Código inválido"));
        if (!c.esValido(LocalDateTime.now())) {
            throw new NegocioException("El código expiró o ya fue utilizado");
        }
        Usuario u = usuarioRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NegocioException("Código inválido"));
        u.setPasswordHash(encoder.encode(req.passwordNueva()));
        c.setUsado(true);
        usuarioRepo.save(u);
        codigoRepo.save(c);
        return new MensajeResponse("Contraseña actualizada correctamente");
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwtService.generarToken(u), "Bearer", jwtService.getExpiracionMinutos(), UsuarioResponse.desde(u));
    }

    static String vacioANulo(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
