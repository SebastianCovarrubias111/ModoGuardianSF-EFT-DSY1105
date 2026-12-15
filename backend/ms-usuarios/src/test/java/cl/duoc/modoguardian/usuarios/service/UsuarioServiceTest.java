package cl.duoc.modoguardian.usuarios.service;

import cl.duoc.modoguardian.usuarios.dto.*;
import cl.duoc.modoguardian.usuarios.entity.Rol;
import cl.duoc.modoguardian.usuarios.entity.Usuario;
import cl.duoc.modoguardian.usuarios.exception.NegocioException;
import cl.duoc.modoguardian.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.modoguardian.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {

    private UsuarioRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private UsuarioService service;
    private Usuario ana;

    @BeforeEach
    void setUp() {
        repo = mock(UsuarioRepository.class);
        service = new UsuarioService(repo, encoder);
        ana = new Usuario("Ana", "ana@mail.cl", encoder.encode("Clave123"), null, Rol.CLIENTE);
        ana.setId(2L);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void listarFiltraPorRol() {
        when(repo.findByRol(Rol.CLIENTE)).thenReturn(List.of(ana));
        assertThat(service.listar(Rol.CLIENTE)).hasSize(1);
        when(repo.findAll()).thenReturn(List.of(ana, ana));
        assertThat(service.listar(null)).hasSize(2);
    }

    @Test
    void obtenerInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obtener(9L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void actualizarPerfilCambiaDatosYPassword() {
        when(repo.findByEmailIgnoreCase("ana@mail.cl")).thenReturn(Optional.of(ana));
        UsuarioResponse r = service.actualizarPerfil("ana@mail.cl",
                new ActualizarPerfilRequest("Ana María", "912345678", "Clave123", "Nueva1234"));
        assertThat(r.nombre()).isEqualTo("Ana María");
        assertThat(r.telefono()).isEqualTo("912345678");
        assertThat(encoder.matches("Nueva1234", ana.getPasswordHash())).isTrue();
    }

    @Test
    void actualizarPerfilConPasswordActualIncorrectaFalla() {
        when(repo.findByEmailIgnoreCase("ana@mail.cl")).thenReturn(Optional.of(ana));
        assertThatThrownBy(() -> service.actualizarPerfil("ana@mail.cl",
                new ActualizarPerfilRequest("Ana", null, "Mala1234", "Nueva1234")))
                .isInstanceOf(NegocioException.class);
    }

    @Test
    void adminCambiaRolYEstado() {
        when(repo.findById(2L)).thenReturn(Optional.of(ana));
        UsuarioResponse r = service.cambiarRol(2L, new CambiarRolRequest(Rol.OPERADOR, false), "admin@modoguardian.cl");
        assertThat(r.rol()).isEqualTo("OPERADOR");
        assertThat(r.activo()).isFalse();
    }

    @Test
    void adminNoPuedeEliminarseASiMismo() {
        when(repo.findById(2L)).thenReturn(Optional.of(ana));
        assertThatThrownBy(() -> service.eliminar(2L, "ana@mail.cl")).isInstanceOf(NegocioException.class);
        service.eliminar(2L, "admin@modoguardian.cl");
        verify(repo).delete(ana);
    }

    @Test
    void crearUsuarioConRol() {
        when(repo.existsByEmailIgnoreCase("op@mail.cl")).thenReturn(false);
        UsuarioResponse r = service.crear(new CrearUsuarioRequest("Operador Uno", "op@mail.cl", "Clave123", "", Rol.OPERADOR));
        assertThat(r.rol()).isEqualTo("OPERADOR");
    }
}
