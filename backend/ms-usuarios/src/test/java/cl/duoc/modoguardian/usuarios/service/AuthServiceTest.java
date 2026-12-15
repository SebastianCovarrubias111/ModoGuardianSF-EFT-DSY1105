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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UsuarioRepository usuarioRepo;
    private CodigoRecuperacionRepository codigoRepo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private AuthService service;

    @BeforeEach
    void setUp() {
        usuarioRepo = mock(UsuarioRepository.class);
        codigoRepo = mock(CodigoRecuperacionRepository.class);
        JwtService jwt = new JwtService("clave-de-pruebas-unitarias-con-mas-de-32-caracteres", 60);
        service = new AuthService(usuarioRepo, codigoRepo, encoder, jwt, true, 15);
        when(usuarioRepo.save(any())).thenAnswer(i -> {
            Usuario u = i.getArgument(0);
            if (u.getId() == null) u.setId(1L);
            return u;
        });
    }

    @Test
    void registrarCreaClienteConPasswordEncriptada() {
        when(usuarioRepo.existsByEmailIgnoreCase("ana@mail.cl")).thenReturn(false);
        AuthResponse r = service.registrar(new RegistroRequest("Ana Pérez", "ANA@mail.cl", "Clave123", ""));
        assertThat(r.token()).isNotBlank();
        assertThat(r.usuario().rol()).isEqualTo("CLIENTE");
        assertThat(r.usuario().email()).isEqualTo("ana@mail.cl");
        assertThat(r.usuario().telefono()).isNull();
    }

    @Test
    void registrarCorreoDuplicadoLanzaConflicto() {
        when(usuarioRepo.existsByEmailIgnoreCase("ana@mail.cl")).thenReturn(true);
        assertThatThrownBy(() -> service.registrar(new RegistroRequest("Ana", "ana@mail.cl", "Clave123", null)))
                .isInstanceOf(ConflictoException.class)
                .satisfies(e -> assertThat(((ConflictoException) e).getEstado()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void loginCorrectoDevuelveToken() {
        Usuario u = new Usuario("Ana", "ana@mail.cl", encoder.encode("Clave123"), null, Rol.OPERADOR);
        u.setId(5L);
        when(usuarioRepo.findByEmailIgnoreCase("ana@mail.cl")).thenReturn(Optional.of(u));
        AuthResponse r = service.login(new LoginRequest("ana@mail.cl", "Clave123"));
        assertThat(r.usuario().rol()).isEqualTo("OPERADOR");
        assertThat(r.tipo()).isEqualTo("Bearer");
    }

    @Test
    void loginPasswordIncorrectaLanza401() {
        Usuario u = new Usuario("Ana", "ana@mail.cl", encoder.encode("Clave123"), null, Rol.CLIENTE);
        when(usuarioRepo.findByEmailIgnoreCase("ana@mail.cl")).thenReturn(Optional.of(u));
        assertThatThrownBy(() -> service.login(new LoginRequest("ana@mail.cl", "Otra1234")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void loginCuentaDesactivadaLanzaError() {
        Usuario u = new Usuario("Ana", "ana@mail.cl", encoder.encode("Clave123"), null, Rol.CLIENTE);
        u.setActivo(false);
        when(usuarioRepo.findByEmailIgnoreCase("ana@mail.cl")).thenReturn(Optional.of(u));
        assertThatThrownBy(() -> service.login(new LoginRequest("ana@mail.cl", "Clave123")))
                .hasMessageContaining("desactivada");
    }

    @Test
    void recuperarGeneraCodigoDeSeisDigitos() {
        when(usuarioRepo.existsByEmailIgnoreCase("ana@mail.cl")).thenReturn(true);
        RecuperarResponse r = service.solicitarRecuperacion(new RecuperarRequest("ana@mail.cl"));
        assertThat(r.codigo()).matches("\\d{6}");
        verify(codigoRepo).save(any(CodigoRecuperacion.class));
    }

    @Test
    void recuperarCorreoInexistenteNoRevelaInformacion() {
        when(usuarioRepo.existsByEmailIgnoreCase("x@mail.cl")).thenReturn(false);
        RecuperarResponse r = service.solicitarRecuperacion(new RecuperarRequest("x@mail.cl"));
        assertThat(r.codigo()).isNull();
        verify(codigoRepo, never()).save(any());
    }

    @Test
    void restablecerConCodigoValidoCambiaPassword() {
        Usuario u = new Usuario("Ana", "ana@mail.cl", encoder.encode("Vieja123"), null, Rol.CLIENTE);
        CodigoRecuperacion c = new CodigoRecuperacion("ana@mail.cl", "123456", LocalDateTime.now().plusMinutes(5));
        when(codigoRepo.findTopByEmailIgnoreCaseAndCodigoOrderByIdDesc("ana@mail.cl", "123456")).thenReturn(Optional.of(c));
        when(usuarioRepo.findByEmailIgnoreCase("ana@mail.cl")).thenReturn(Optional.of(u));
        service.restablecer(new RestablecerRequest("ana@mail.cl", "123456", "Nueva1234"));
        assertThat(encoder.matches("Nueva1234", u.getPasswordHash())).isTrue();
        assertThat(c.isUsado()).isTrue();
    }

    @Test
    void restablecerConCodigoExpiradoFalla() {
        CodigoRecuperacion c = new CodigoRecuperacion("ana@mail.cl", "123456", LocalDateTime.now().minusMinutes(1));
        when(codigoRepo.findTopByEmailIgnoreCaseAndCodigoOrderByIdDesc("ana@mail.cl", "123456")).thenReturn(Optional.of(c));
        assertThatThrownBy(() -> service.restablecer(new RestablecerRequest("ana@mail.cl", "123456", "Nueva1234")))
                .isInstanceOf(NegocioException.class);
    }
}
