package cl.duoc.modoguardian.usuarios.service;

import cl.duoc.modoguardian.usuarios.dto.*;
import cl.duoc.modoguardian.usuarios.entity.Rol;
import cl.duoc.modoguardian.usuarios.entity.Usuario;
import cl.duoc.modoguardian.usuarios.exception.ConflictoException;
import cl.duoc.modoguardian.usuarios.exception.NegocioException;
import cl.duoc.modoguardian.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.modoguardian.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public List<UsuarioResponse> listar(Rol rol) {
        List<Usuario> lista = rol == null ? repo.findAll() : repo.findByRol(rol);
        return lista.stream().map(UsuarioResponse::desde).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    public UsuarioResponse obtenerPorEmail(String email) {
        return UsuarioResponse.desde(repo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado")));
    }

    @Transactional
    public UsuarioResponse crear(CrearUsuarioRequest req) {
        String email = req.email().trim().toLowerCase();
        if (repo.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        Usuario u = new Usuario(req.nombre().trim(), email, encoder.encode(req.password()),
                AuthService.vacioANulo(req.telefono()), req.rol());
        return UsuarioResponse.desde(repo.save(u));
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(String email, ActualizarPerfilRequest req) {
        Usuario u = repo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        u.setNombre(req.nombre().trim());
        u.setTelefono(AuthService.vacioANulo(req.telefono()));
        if (req.passwordNueva() != null && !req.passwordNueva().isBlank()) {
            if (req.passwordActual() == null || !encoder.matches(req.passwordActual(), u.getPasswordHash())) {
                throw new NegocioException("La contraseña actual no es correcta");
            }
            u.setPasswordHash(encoder.encode(req.passwordNueva()));
        }
        return UsuarioResponse.desde(repo.save(u));
    }

    @Transactional
    public UsuarioResponse cambiarRol(Long id, CambiarRolRequest req, String emailSolicitante) {
        Usuario u = buscar(id);
        if (u.getEmail().equalsIgnoreCase(emailSolicitante) && req.rol() != Rol.ADMIN) {
            throw new NegocioException("No puede quitarse a sí mismo el rol de administrador");
        }
        u.setRol(req.rol());
        if (req.activo() != null) {
            u.setActivo(req.activo());
        }
        return UsuarioResponse.desde(repo.save(u));
    }

    @Transactional
    public void eliminar(Long id, String emailSolicitante) {
        Usuario u = buscar(id);
        if (u.getEmail().equalsIgnoreCase(emailSolicitante)) {
            throw new NegocioException("No puede eliminar su propia cuenta");
        }
        repo.delete(u);
    }

    private Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no encontrado"));
    }
}
