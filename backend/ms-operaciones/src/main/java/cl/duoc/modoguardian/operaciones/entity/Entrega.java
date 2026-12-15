package cl.duoc.modoguardian.operaciones.entity;

import jakarta.persistence.*;

/** Registro de entrega con evidencia nativa del dispositivo: foto (cámara) y coordenadas (GPS). */
@Entity
@Table(name = "entregas")
public class Entrega extends EntidadBase {

    @OneToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private Pedido pedido;

    @Column(name = "operador_email", nullable = false, length = 120)
    private String operadorEmail;

    @Column(nullable = false)
    private boolean exitosa;

    private Double latitud;
    private Double longitud;

    @Lob
    @Column(name = "foto_base64", columnDefinition = "LONGTEXT")
    private String fotoBase64;

    @Column(length = 255)
    private String observacion;

    public Entrega() { }

    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public String getOperadorEmail() { return operadorEmail; }
    public void setOperadorEmail(String operadorEmail) { this.operadorEmail = operadorEmail; }
    public boolean isExitosa() { return exitosa; }
    public void setExitosa(boolean exitosa) { this.exitosa = exitosa; }
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    public String getFotoBase64() { return fotoBase64; }
    public void setFotoBase64(String fotoBase64) { this.fotoBase64 = fotoBase64; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
