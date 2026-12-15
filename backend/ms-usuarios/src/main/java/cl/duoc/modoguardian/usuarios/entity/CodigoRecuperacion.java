package cl.duoc.modoguardian.usuarios.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "codigos_recuperacion")
public class CodigoRecuperacion extends EntidadBase {

    @Column(nullable = false, length = 120)
    private String email;

    @Column(nullable = false, length = 6)
    private String codigo;

    @Column(name = "expira_en", nullable = false)
    private LocalDateTime expiraEn;

    @Column(nullable = false)
    private boolean usado = false;

    public CodigoRecuperacion() { }

    public CodigoRecuperacion(String email, String codigo, LocalDateTime expiraEn) {
        this.email = email;
        this.codigo = codigo;
        this.expiraEn = expiraEn;
    }

    public boolean esValido(LocalDateTime ahora) {
        return !usado && ahora.isBefore(expiraEn);
    }

    public String getEmail() { return email; }
    public String getCodigo() { return codigo; }
    public LocalDateTime getExpiraEn() { return expiraEn; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
}
